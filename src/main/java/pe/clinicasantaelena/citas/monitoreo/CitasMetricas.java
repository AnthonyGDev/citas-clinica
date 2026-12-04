package pe.clinicasantaelena.citas.monitoreo;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/**
 * Métricas de negocio del sistema de citas, publicadas en /actuator/prometheus.
 * <ul>
 *   <li>{@code citas_reservadas_total{especialidad}}: citas creadas (RF04).</li>
 *   <li>{@code citas_canceladas_total} y {@code citas_reprogramadas_total} (RF05).</li>
 *   <li>{@code citas_conflicto_horario_total}: intentos rechazados por duplicidad (RF07).</li>
 *   <li>{@code login_fallidos_total}: intentos de inicio de sesion fallidos (RN04, ataques de fuerza bruta).</li>
 *   <li>{@code notificaciones_fallidas_total}: correos SMTP que no se enviaron (RF06).</li>
 *   <li>{@code citas_reserva_duracion_seconds}: tiempo de la operación de reserva.</li>
 * </ul>
 * Se inyecta en los servicios; los servicios no dependen de Prometheus (Micrometer abstrae el sistema de
 * monitoreo, igual que SLF4J abstrae el de logs).
 */
@Component
public class CitasMetricas {

    private final MeterRegistry registro;
    private final Counter canceladas;
    private final Counter reprogramadas;
    private final Counter conflictos;
    private final Counter loginFallidos;
    private final Counter notificacionesFallidas;
    private final Timer duracionReserva;

    /** @param registro registro de Micrometer (Prometheus en ejecucion, en memoria en pruebas) */
    public CitasMetricas(MeterRegistry registro) {
        this.registro = registro;
        this.canceladas = Counter.builder("citas_canceladas_total").description("Citas canceladas").register(registro);
        this.reprogramadas = Counter.builder("citas_reprogramadas_total").description("Citas reprogramadas").register(registro);
        this.conflictos = Counter.builder("citas_conflicto_horario_total")
                .description("Reservas rechazadas porque el bloque ya estaba ocupado").register(registro);
        this.loginFallidos = Counter.builder("login_fallidos_total").description("Intentos de inicio de sesión fallidos").register(registro);
        this.notificacionesFallidas = Counter.builder("notificaciones_fallidas_total").description("Correos no enviados").register(registro);
        this.duracionReserva = Timer.builder("citas_reserva_duracion")
                .description("Tiempo de la operación de reserva")
                .publishPercentiles(0.5, 0.95)
                .register(registro);
    }

    /** @param especialidad especialidad de la cita reservada */
    public void citaReservada(String especialidad) {
        Counter.builder("citas_reservadas_total").tag("especialidad", especialidad).register(registro).increment();
    }

    public void citaCancelada()          { canceladas.increment(); }
    public void citaReprogramada()       { reprogramadas.increment(); }
    public void conflictoHorario()       { conflictos.increment(); }
    public void loginFallido()           { loginFallidos.increment(); }
    public void notificacionFallida()    { notificacionesFallidas.increment(); }

    /** Mide el tiempo de una reserva: {@code metricas.medirReserva(() -> reservar(...))}. */
    public <T> T medirReserva(Supplier<T> operacion) {
        return duracionReserva.record(operacion);
    }
}
