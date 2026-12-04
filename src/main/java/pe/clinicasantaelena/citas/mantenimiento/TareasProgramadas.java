package pe.clinicasantaelena.citas.mantenimiento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import pe.clinicasantaelena.citas.service.CitaService;
import pe.clinicasantaelena.citas.service.UsuarioService;

/**
 * Cron jobs dentro de la aplicacion (mantenimiento de datos). Los horarios estan en application.yml
 * ({@code citas.tareas.*}) con expresiones cron de Spring: segundo minuto hora dia mes dia-semana.
 *
 * <p>Las tareas de infraestructura (backups, prueba de restauracion, limpieza de logs, vigilancia)
 * estan en el crontab del servidor: ver {@code mantenimiento/crontab.txt}.</p>
 */
@Configuration
@EnableScheduling
public class TareasProgramadas {

    private static final Logger log = LoggerFactory.getLogger(TareasProgramadas.class);

    private final CitaService citaService;
    private final UsuarioService usuarioService;

    /**
     * @param citaService    citas
     * @param usuarioService cuentas de usuario
     */
    public TareasProgramadas(CitaService citaService, UsuarioService usuarioService) {
        this.citaService = citaService;
        this.usuarioService = usuarioService;
    }

    /** Cada hora: recordatorio por correo a las citas que empiezan en 24 horas (RF06, reduce ausentismo). */
    @Scheduled(cron = "${citas.tareas.recordatorios}", zone = "${citas.tareas.zona}")
    public void enviarRecordatorios() {
        int enviados = citaService.enviarRecordatorios();
        log.info("Tarea recordatorios: {} correos enviados", enviados);
    }

    /** 23:00: las citas del dia que el medico no cerro pasan a NO_ASISTIO (indicador R02 exacto). */
    @Scheduled(cron = "${citas.tareas.no-asistidas}", zone = "${citas.tareas.zona}")
    public void marcarNoAsistidas() {
        int marcadas = citaService.marcarNoAsistidasDelDia();
        log.info("Tarea no asistidas: {} citas actualizadas", marcadas);
    }

    /** Cada 5 minutos: libera las cuentas cuyo bloqueo de 15 minutos ya vencio (RN04). */
    @Scheduled(cron = "${citas.tareas.desbloqueo}", zone = "${citas.tareas.zona}")
    public void liberarBloqueosVencidos() {
        int liberadas = usuarioService.liberarBloqueosVencidos();
        if (liberadas > 0) {
            log.info("Tarea desbloqueo: {} cuentas liberadas", liberadas);
        }
    }
}
