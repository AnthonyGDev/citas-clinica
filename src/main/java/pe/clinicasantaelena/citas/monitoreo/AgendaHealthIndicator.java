package pe.clinicasantaelena.citas.monitoreo;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import pe.clinicasantaelena.citas.dao.HorarioDao;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Indicador de salud propio del negocio, visible en {@code /actuator/health} como "agenda".
 * Ademas de que la base de datos responda (indicador "db" de Spring), verifica que existan turnos
 * activos para hoy: sin ellos ningun paciente podria reservar aunque el sistema este "arriba".
 */
@Component("agenda")
public class AgendaHealthIndicator implements HealthIndicator {

    private final HorarioDao horarioDao;
    private final Clock clock;

    /**
     * @param horarioDao DAO de horarios
     * @param clock      reloj del sistema
     */
    public AgendaHealthIndicator(HorarioDao horarioDao, Clock clock) {
        this.horarioDao = horarioDao;
        this.clock = clock;
    }

    @Override
    public Health health() {
        try {
            DayOfWeek hoy = LocalDate.now(clock).getDayOfWeek();
            int turnos = horarioDao.contarActivosPorDia(hoy);
            Health.Builder b = Health.up().withDetail("turnosHoy", turnos);
            if (turnos == 0) {
                // Un domingo sin atencion es normal: se informa como aviso, sin marcar DOWN
                b.withDetail("aviso", "No hay turnos activos hoy");
            }
            return b.build();
        } catch (RuntimeException e) {
            return Health.down().withDetail("error", e.getClass().getSimpleName()).build();
        }
    }
}
