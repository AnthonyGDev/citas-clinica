package pe.clinicasantaelena.citas.seguridad;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import pe.clinicasantaelena.citas.model.Rol;
import pe.clinicasantaelena.citas.security.UsuarioAutenticado;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de seguridad automatizadas (Taller de Pruebas de Seguridad, OWASP Top 10):
 * control de acceso por rol (A01), CSRF (A08), cabeceras y manejo de errores (A05) y autenticacion (A07).
 */
@SpringBootTest
@AutoConfigureMockMvc
class SeguridadWebTest {

    private static final UsuarioAutenticado PACIENTE = new UsuarioAutenticado(10L, "maria.torres@correo.pe", "x",
            Rol.PACIENTE, 1L, "María Torres Salas", true, true);

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("SEG-01 (A01): un usuario anónimo es redirigido al login")
    void anonimoRedirigidoAlLogin() throws Exception {
        mvc.perform(get("/paciente/mis-citas"))
           .andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @DisplayName("SEG-02 (A01): un paciente no puede entrar a los reportes de administración")
    void pacienteNoAccedeAReportes() throws Exception {
        mvc.perform(get("/admin/reportes").with(user("p").roles("PACIENTE"))).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("SEG-03 (A01): un médico no puede gestionar catálogos")
    void medicoNoAccedeACatalogos() throws Exception {
        mvc.perform(get("/admin/medicos").with(user("m").roles("MEDICO"))).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("SEG-04 (A01): un paciente no puede usar la pantalla de recepción")
    void pacienteNoAccedeARecepcion() throws Exception {
        mvc.perform(get("/recepcion/citas").with(user("p").roles("PACIENTE"))).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("SEG-05 (A08): un POST sin token CSRF es rechazado")
    void postSinCsrfRechazado() throws Exception {
        mvc.perform(post("/paciente/citas/1/cancelar").with(user(PACIENTE))).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("SEG-06 (A01, A05): una cita ajena o inexistente responde 404 sin mostrar trazas")
    void citaAjenaSinTrazas() throws Exception {
        mvc.perform(get("/paciente/citas/999999/confirmacion").with(user(PACIENTE)))
           .andExpect(status().isNotFound())
           .andExpect(content().string(not(containsString("Exception"))));
    }

    @Test
    @DisplayName("SEG-07 (A05): las respuestas incluyen CSP, nosniff y X-Frame-Options")
    void cabecerasDeSeguridad() throws Exception {
        mvc.perform(get("/login"))
           .andExpect(header().string("Content-Security-Policy", containsString("script-src 'self'")))
           .andExpect(header().string("X-Content-Type-Options", "nosniff"))
           .andExpect(header().string("X-Frame-Options", "DENY"));
    }

    @Test
    @DisplayName("SEG-08 (A07): una contraseña incorrecta devuelve un mensaje genérico")
    void loginIncorrectoGenerico() throws Exception {
        mvc.perform(formLogin("/login").userParameter("correo").user("no.existe@correo.pe").password("Otra2026"))
           .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    @DisplayName("SEG-09 (A05): los endpoints de gestión (loggers, metrics) no son públicos")
    void actuatorProtegido() throws Exception {
        mvc.perform(get("/actuator/loggers")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/actuator/metrics").with(user("p").roles("PACIENTE"))).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("SEG-10 (monitoreo): /actuator/health responde UP sin exponer detalles internos")
    void healthPublicoSinDetalles() throws Exception {
        mvc.perform(get("/actuator/health"))
           .andExpect(status().isOk())
           .andExpect(content().string(containsString("\"status\":\"UP\"")))
           .andExpect(content().string(not(containsString("jdbc"))));
    }
}
