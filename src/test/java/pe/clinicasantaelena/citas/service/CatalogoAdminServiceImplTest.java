package pe.clinicasantaelena.citas.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.clinicasantaelena.citas.dto.HorarioForm;
import pe.clinicasantaelena.citas.dto.MedicoForm;
import pe.clinicasantaelena.citas.exception.ReglaNegocioException;
import pe.clinicasantaelena.citas.fake.Fakes;
import pe.clinicasantaelena.citas.model.CanalReserva;
import pe.clinicasantaelena.citas.model.Cita;
import pe.clinicasantaelena.citas.model.EstadoCita;
import pe.clinicasantaelena.citas.model.Medico;
import pe.clinicasantaelena.citas.model.Rol;
import pe.clinicasantaelena.citas.service.impl.CatalogoAdminServiceImpl;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas del mantenimiento de catalogos (RF09, RN06). */
class CatalogoAdminServiceImplTest {

    private static final ZoneId LIMA = ZoneId.of("America/Lima");
    private static final Clock RELOJ = Clock.fixed(LocalDateTime.of(2026, 11, 2, 10, 0).atZone(LIMA).toInstant(), LIMA);

    private Fakes.MedicoDaoEnMemoria medicoDao;
    private Fakes.HorarioDaoEnMemoria horarioDao;
    private Fakes.CitaDaoEnMemoria citaDao;
    private Fakes.UsuarioDaoEnMemoria usuarioDao;
    private CatalogoAdminService servicio;

    @BeforeEach
    void setUp() {
        medicoDao = new Fakes.MedicoDaoEnMemoria();
        horarioDao = new Fakes.HorarioDaoEnMemoria();
        citaDao = new Fakes.CitaDaoEnMemoria();
        usuarioDao = new Fakes.UsuarioDaoEnMemoria();
        servicio = new CatalogoAdminServiceImpl(medicoDao, horarioDao, citaDao, usuarioDao, List::of,
                new Fakes.CodificadorFalso(), RELOJ);
    }

    @Test
    @DisplayName("RF09: registra al médico con su cuenta de rol MEDICO y contraseña cifrada")
    void registraMedicoConCuenta() {
        Medico m = servicio.registrarMedico(form("045821", "LRamos@Clinicasantaelena.pe"));

        assertTrue(m.isActivo());
        assertEquals(Rol.MEDICO, usuarioDao.usuarios.get("lramos@clinicasantaelena.pe").getRol());
        assertEquals("hash:Clinica2026", usuarioDao.usuarios.get("lramos@clinicasantaelena.pe").getPasswordHash());
        assertThrows(ReglaNegocioException.class, () -> servicio.registrarMedico(form("045821", "otro@clinica.pe")));
    }

    @Test
    @DisplayName("RF09: no se desactiva un médico con citas vigentes")
    void noDesactivaMedicoConCitas() {
        Medico m = servicio.registrarMedico(form("045821", "lramos@clinicasantaelena.pe"));
        citaDao.insertar(cita(m.getId(), LocalDate.of(2026, 11, 5)));

        assertThrows(ReglaNegocioException.class, () -> servicio.cambiarEstadoMedico(m.getId(), false));
        assertTrue(medicoDao.medicos.get(m.getId()).isActivo());
    }

    @Test
    @DisplayName("RF09: agrega un turno y rechaza otro que se cruza el mismo día")
    void rechazaTurnoQueSeCruza() {
        Medico m = servicio.registrarMedico(form("045821", "lramos@clinicasantaelena.pe"));
        servicio.agregarHorario(turno(m.getId(), LocalTime.of(8, 0), LocalTime.of(12, 0), 20));

        assertThrows(ReglaNegocioException.class,
                () -> servicio.agregarHorario(turno(m.getId(), LocalTime.of(11, 0), LocalTime.of(13, 0), 20)));
        assertEquals(1, horarioDao.listarPorMedico(m.getId()).size());
    }

    @Test
    @DisplayName("RN06: rechaza una duración de bloque no permitida")
    void rechazaDuracionNoPermitida() {
        Medico m = servicio.registrarMedico(form("045821", "lramos@clinicasantaelena.pe"));
        assertThrows(ReglaNegocioException.class,
                () -> servicio.agregarHorario(turno(m.getId(), LocalTime.of(14, 0), LocalTime.of(18, 0), 25)));
        assertFalse(horarioDao.horarios.stream().anyMatch(h -> h.getDuracionMin() == 25));
    }

    private static MedicoForm form(String cmp, String correo) {
        MedicoForm f = new MedicoForm();
        f.setNombres("Luis");
        f.setApellidos("Ramos Paredes");
        f.setCmp(cmp);
        f.setCorreo(correo);
        f.setIdEspecialidad(1L);
        f.setIdConsultorio(1L);
        f.setPassword("Clinica2026");
        return f;
    }

    private static HorarioForm turno(Long idMedico, LocalTime inicio, LocalTime fin, int duracion) {
        HorarioForm f = new HorarioForm();
        f.setIdMedico(idMedico);
        f.setDia(DayOfWeek.MONDAY);
        f.setHoraInicio(inicio);
        f.setHoraFin(fin);
        f.setDuracionMin(duracion);
        return f;
    }

    private static Cita cita(Long idMedico, LocalDate fecha) {
        Cita c = new Cita();
        c.setIdPaciente(1L);
        c.setIdMedico(idMedico);
        c.setFecha(fecha);
        c.setHoraInicio(LocalTime.of(9, 0));
        c.setHoraFin(LocalTime.of(9, 20));
        c.setEstado(EstadoCita.CONFIRMADA);
        c.setCanal(CanalReserva.WEB);
        return c;
    }
}
