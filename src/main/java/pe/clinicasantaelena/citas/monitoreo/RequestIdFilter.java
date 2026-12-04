package pe.clinicasantaelena.citas.monitoreo;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import pe.clinicasantaelena.citas.util.DatosSensibles;

import java.io.IOException;
import java.util.UUID;

/**
 * Agrega a cada petición un identificador único (requestId) y el usuario autenticado
 * en el MDC de SLF4J. Así, todas las líneas de log de una misma petición se pueden
 * filtrar juntas en el archivo JSON. También devuelve el requestId en la cabecera
 * {@code X-Request-Id} para que soporte pueda pedirlo al usuario.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 10) // después del filtro de Spring Security
public class RequestIdFilter extends OncePerRequestFilter {

    static final String CABECERA = "X-Request-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        try {
            MDC.put("requestId", requestId);
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            // El correo se enmascara: el log no debe guardar datos personales completos (Ley 29733)
            MDC.put("usuario", auth != null && auth.isAuthenticated()
                    ? DatosSensibles.enmascararCorreo(auth.getName()) : "anon");
            res.setHeader(CABECERA, requestId);
            chain.doFilter(req, res);
        } finally {
            MDC.clear(); // evita que el dato pase a otra petición del mismo hilo
        }
    }
}
