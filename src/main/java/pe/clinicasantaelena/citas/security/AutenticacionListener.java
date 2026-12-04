package pe.clinicasantaelena.citas.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;
import pe.clinicasantaelena.citas.monitoreo.CitasMetricas;
import pe.clinicasantaelena.citas.service.UsuarioService;
import pe.clinicasantaelena.citas.util.DatosSensibles;

/**
 * Escucha los eventos de autenticacion de Spring Security para aplicar la regla RN04
 * (bloqueo tras 3 intentos fallidos).
 */
@Component
public class AutenticacionListener {

    /** Logger del archivo seguridad.json (ver logback-spring.xml). */
    private static final Logger SEGURIDAD = LoggerFactory.getLogger("SEGURIDAD");

    private final UsuarioService usuarioService;
    private final CitasMetricas metricas;

    /**
     * @param usuarioService servicio de usuarios
     * @param metricas       metricas de seguridad (login_fallidos_total)
     */
    public AutenticacionListener(UsuarioService usuarioService, CitasMetricas metricas) {
        this.usuarioService = usuarioService;
        this.metricas = metricas;
    }

    /** @param evento contrasena incorrecta */
    @EventListener
    public void alFallar(AuthenticationFailureBadCredentialsEvent evento) {
        metricas.loginFallido();
        SEGURIDAD.warn("Login fallido para {}", DatosSensibles.enmascararCorreo(evento.getAuthentication().getName()));
        usuarioService.registrarIntentoFallido(evento.getAuthentication().getName());
    }

    /** @param evento ingreso correcto */
    @EventListener
    public void alIngresar(AuthenticationSuccessEvent evento) {
        usuarioService.registrarIngresoExitoso(evento.getAuthentication().getName());
    }
}
