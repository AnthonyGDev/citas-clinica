package pe.clinicasantaelena.citas.flujo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import pe.clinicasantaelena.citas.dto.BloqueHorario;
import pe.clinicasantaelena.citas.model.Rol;
import pe.clinicasantaelena.citas.security.UsuarioAutenticado;
import pe.clinicasantaelena.citas.service.AgendaService;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas funcionales de punta a punta (sistema completo + H2 con datos demo): cada prueba recorre
 * un flujo de usuario por HTTP con MockMvc. Son pruebas de caja negra sobre los requerimientos.
 * {@code @Transactional} revierte los cambios de cada prueba.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FlujoReservaIT {

    /** Medico de Pediatria (lunes a viernes 09:00-13:00); la paciente demo no tiene citas en esa especialidad. */
    private static final long ID_MEDICO = 4L;
    private static final long ID_ESPECIALIDAD = 5L;

    private static final UsuarioAutenticado PACIENTE = new UsuarioAutenticado(10L, "maria.torres@correo.pe", "x",
            Rol.PACIENTE, 1L, "María Torres Salas", true, true);
    private static final UsuarioAutenticado MEDICO = new UsuarioAutenticado(2L, "lramos@clinicasantaelena.pe", "x",
            Rol.MEDICO, 1L, "Dr(a). Luis Ramos Paredes", true, true);
    private static final UsuarioAutenticado RECEPCION = new UsuarioAutenticado(13L, "recepcion@clinicasantaelena.pe",
            "x", Rol.RECEPCIONISTA, null, "Recepción", true, true);
    private static final UsuarioAutenticado ADMIN = new UsuarioAutenticado(1L, "admin@clinicasantaelena.pe", "x",
            Rol.ADMINISTRADOR, null, "Administración", true, true);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AgendaService agenda;

    @Autowired
    private Clock clock;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    @DisplayName("FR-01 (RF01): inicio de sesión con usuario demo lleva al inicio del paciente")
    void loginPaciente() throws Exception {
        mvc.perform(formLogin("/login").userParameter("correo").user("maria.torres@correo.pe").password("Clinica2026"))
           .andExpect(redirectedUrl("/paciente/inicio"));
    }

    @Test
    @DisplayName("FR-02 (RF03, RF04): reservar un bloque libre muestra la confirmación con el código")
    void reservarYConfirmar() throws Exception {
        Bloque b = bloquesLibres(1).get(0);
        String confirmacion = reservar(b);

        mvc.perform(get(confirmacion).with(user(PACIENTE)))
           .andExpect(status().isOk())
           .andExpect(content().string(org.hamcrest.Matchers.containsString("CSE-")));
    }

    @Test
    @DisplayName("FR-03 (RF05): cancelar una cita propia con más de 24 h la deja cancelada")
    void reservarYCancelar() throws Exception {
        String confirmacion = reservar(bloquesLibres(1).get(0));
        String id = confirmacion.split("/")[3];

        mvc.perform(post("/paciente/citas/" + id + "/cancelar").with(user(PACIENTE)).with(csrf()))
           .andExpect(redirectedUrl("/paciente/mis-citas"))
           .andExpect(flash().attribute("exito", "Tu cita fue cancelada y el horario quedó libre."));
    }

    @Test
    @DisplayName("FR-04 (RF05): reprogramar mueve la cita a otro bloque y genera una nueva confirmación")
    void reprogramar() throws Exception {
        List<Bloque> libres = bloquesLibres(2);
        String id = reservar(libres.get(0)).split("/")[3];
        Bloque nuevo = libres.get(1);

        MvcResult r = mvc.perform(post("/paciente/citas/" + id + "/reprogramar").with(user(PACIENTE)).with(csrf())
                        .param("fecha", nuevo.fecha().toString()).param("hora", nuevo.hora().toString()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        assertThat(r.getResponse().getRedirectedUrl()).endsWith("/confirmacion").doesNotContain("/" + id + "/");
    }

    @Test
    @DisplayName("FR-05 (RF04, P07): recepción registra una cita presencial buscando al paciente por DNI")
    void recepcionRegistraCita() throws Exception {
        // Paciente nuevo sin citas (los pacientes demo tienen citas aleatorias y podrian chocar con RN03)
        jdbc.update("INSERT INTO paciente (dni, nombres, apellidos, consentimiento_datos) "
                + "VALUES ('88888888', 'Prueba', 'Recepción', TRUE)");
        Bloque b = bloquesLibres(1).get(0);
        mvc.perform(post("/recepcion/citas").with(user(RECEPCION)).with(csrf())
                        .param("dni", "88888888").param("idEspecialidad", String.valueOf(ID_ESPECIALIDAD))
                        .param("idMedico", String.valueOf(ID_MEDICO)).param("fecha", b.fecha().toString())
                        .param("hora", b.hora().toString()))
           .andExpect(redirectedUrl("/recepcion/citas"))
           .andExpect(flash().attribute("exito", org.hamcrest.Matchers.containsString("Prueba Recepción")));
    }

    @Test
    @DisplayName("FR-06 (RF08): el médico ve su agenda del día")
    void agendaDelMedico() throws Exception {
        mvc.perform(get("/medico/agenda").with(user(MEDICO)))
           .andExpect(status().isOk())
           .andExpect(content().string(org.hamcrest.Matchers.containsString("Agenda del día")));
    }

    @Test
    @DisplayName("FR-07 (RF10): el administrador descarga R01 en Excel y R03 en PDF")
    void exportaReportes() throws Exception {
        LocalDate hoy = LocalDate.now(clock);
        mvc.perform(get("/admin/reportes/r01").with(user(ADMIN)).param("formato", "xlsx")
                        .param("desde", hoy.minusDays(30).toString()).param("hasta", hoy.toString()))
           .andExpect(status().isOk())
           .andExpect(header().string("Content-Type",
                   "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        mvc.perform(get("/admin/reportes/r03").with(user(ADMIN)).param("formato", "pdf")
                        .param("desde", hoy.minusDays(30).toString()).param("hasta", hoy.toString()))
           .andExpect(status().isOk())
           .andExpect(header().string("Content-Type", "application/pdf"));
    }

    /** Reserva por la web y devuelve la URL de confirmacion. */
    private String reservar(Bloque b) throws Exception {
        MvcResult r = mvc.perform(post("/paciente/reservar").with(user(PACIENTE)).with(csrf())
                        .param("idEspecialidad", String.valueOf(ID_ESPECIALIDAD))
                        .param("idMedico", String.valueOf(ID_MEDICO))
                        .param("fecha", b.fecha().toString())
                        .param("hora", b.hora().toString()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        String url = r.getResponse().getRedirectedUrl();
        assertThat(url).startsWith("/paciente/citas/").endsWith("/confirmacion");
        return url;
    }

    /** Busca bloques libres del medico a partir de pasado manana (asi siempre faltan mas de 24 h). */
    private List<Bloque> bloquesLibres(int cuantos) {
        List<Bloque> libres = new ArrayList<>();
        LocalDate dia = LocalDate.now(clock).plusDays(2);
        for (int i = 0; i < 30 && libres.size() < cuantos; i++, dia = dia.plusDays(1)) {
            for (BloqueHorario b : agenda.bloquesDelDia(ID_MEDICO, dia)) {
                if (b.isLibre() && libres.size() < cuantos) {
                    libres.add(new Bloque(dia, b.getHora()));
                }
            }
        }
        assertThat(libres).hasSize(cuantos);
        return libres;
    }

    private record Bloque(LocalDate fecha, LocalTime hora) { }
}
