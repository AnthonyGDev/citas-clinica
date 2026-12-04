package pe.clinicasantaelena.citas.service.impl;

import com.google.common.base.Preconditions;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.clinicasantaelena.citas.dao.CitaDao;
import pe.clinicasantaelena.citas.dao.PacienteDao;
import pe.clinicasantaelena.citas.dto.BloqueHorario;
import pe.clinicasantaelena.citas.dto.SolicitudReserva;
import pe.clinicasantaelena.citas.exception.HorarioOcupadoException;
import pe.clinicasantaelena.citas.exception.RecursoNoEncontradoException;
import pe.clinicasantaelena.citas.exception.ReglaNegocioException;
import pe.clinicasantaelena.citas.model.CanalReserva;
import pe.clinicasantaelena.citas.model.Cita;
import pe.clinicasantaelena.citas.model.EstadoCita;
import pe.clinicasantaelena.citas.model.Medico;
import pe.clinicasantaelena.citas.model.Paciente;
import pe.clinicasantaelena.citas.monitoreo.CitasMetricas;
import pe.clinicasantaelena.citas.service.AgendaService;
import pe.clinicasantaelena.citas.service.CatalogoService;
import pe.clinicasantaelena.citas.service.CitaService;
import pe.clinicasantaelena.citas.service.NotificacionService;
import pe.clinicasantaelena.citas.util.GeneradorCodigoCita;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Coordina la reserva de citas aplicando la doble barrera contra duplicados (RF07):
 * <ol>
 *   <li>Java: {@link AgendaService#bloqueLibre} verifica que el bloque exista y este libre.</li>
 *   <li>Base de datos: la restriccion UNIQUE {@code uq_cita_bloque} rechaza reservas simultaneas;
 *       el DAO la traduce a {@link HorarioOcupadoException}.</li>
 * </ol>
 */
@Service
@Transactional
public class CitaServiceImpl implements CitaService {

    private static final Logger log = LoggerFactory.getLogger(CitaServiceImpl.class);

    private final CitaDao citaDao;
    private final PacienteDao pacienteDao;
    private final CatalogoService catalogoService;
    private final AgendaService agendaService;
    private final NotificacionService notificacionService;
    private final GeneradorCodigoCita generadorCodigo;
    private final Clock clock;
    private final CitasMetricas metricas;

    /**
     * Inyeccion por constructor: todas las dependencias son interfaces (DIP).
     *
     * @param citaDao             DAO de citas
     * @param pacienteDao         DAO de pacientes
     * @param catalogoService     catalogos
     * @param agendaService       disponibilidad
     * @param notificacionService notificaciones
     * @param generadorCodigo     generador del codigo visible
     * @param clock               reloj del sistema
     */
    public CitaServiceImpl(CitaDao citaDao, PacienteDao pacienteDao, CatalogoService catalogoService,
                           AgendaService agendaService, NotificacionService notificacionService,
                           GeneradorCodigoCita generadorCodigo, Clock clock) {
        this(citaDao, pacienteDao, catalogoService, agendaService, notificacionService, generadorCodigo, clock,
                new CitasMetricas(new SimpleMeterRegistry()));
    }

    /**
     * Constructor que usa Spring: agrega las metricas de negocio (monitoreo).
     *
     * @param citaDao             DAO de citas
     * @param pacienteDao         DAO de pacientes
     * @param catalogoService     catalogos
     * @param agendaService       disponibilidad
     * @param notificacionService notificaciones
     * @param generadorCodigo     generador del codigo visible
     * @param clock               reloj del sistema
     * @param metricas            metricas publicadas en /actuator/prometheus
     */
    @Autowired
    public CitaServiceImpl(CitaDao citaDao, PacienteDao pacienteDao, CatalogoService catalogoService,
                           AgendaService agendaService, NotificacionService notificacionService,
                           GeneradorCodigoCita generadorCodigo, Clock clock, CitasMetricas metricas) {
        this.citaDao = citaDao;
        this.pacienteDao = pacienteDao;
        this.catalogoService = catalogoService;
        this.agendaService = agendaService;
        this.notificacionService = notificacionService;
        this.generadorCodigo = generadorCodigo;
        this.clock = clock;
        this.metricas = metricas;
    }

    @Override
    public Cita reservar(SolicitudReserva s) {
        try {
            return metricas.medirReserva(() -> registrar(s));
        } catch (HorarioOcupadoException e) {
            metricas.conflictoHorario(); // RF07: cuantas veces la doble barrera evito un duplicado
            throw e;
        }
    }

    private Cita registrar(SolicitudReserva s) {
        Preconditions.checkNotNull(s, "La solicitud es obligatoria");
        Preconditions.checkArgument(s.idPaciente() != null && s.idMedico() != null
                && s.fecha() != null && s.hora() != null, "Faltan datos de la reserva");

        Paciente paciente = pacienteDao.buscarPorId(s.idPaciente())
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado"));
        Medico medico = catalogoService.medicoActivo(s.idMedico());

        // 1.a barrera (Java): el bloque debe existir en el horario y estar libre
        BloqueHorario bloque = agendaService.bloqueLibre(medico.getId(), s.fecha(), s.hora())
                .orElseThrow(() -> new HorarioOcupadoException("Ese horario ya no está disponible. Elige otro."));

        // RN03: una sola cita vigente por especialidad
        if (citaDao.existeVigenteEnEspecialidad(paciente.getId(), medico.getIdEspecialidad(),
                LocalDate.now(clock))) {
            throw new ReglaNegocioException("Ya tienes una cita vigente en " + medico.getNombreEspecialidad()
                    + ". Cancélala o espera a ser atendido para reservar otra.");
        }

        Cita cita = new Cita();
        cita.setCodigo(generadorCodigo.siguiente());
        cita.setIdPaciente(paciente.getId());
        cita.setIdMedico(medico.getId());
        cita.setIdConsultorio(medico.getIdConsultorio());
        cita.setFecha(s.fecha());
        cita.setHoraInicio(bloque.getHora());
        cita.setHoraFin(bloque.getHoraFin());
        cita.setEstado(EstadoCita.CONFIRMADA);
        cita.setCanal(s.canal());
        cita.setMotivo(s.motivo());
        cita.setIdUsuarioRegistro(s.idUsuarioRegistro());
        cita.setFechaRegistro(LocalDateTime.now(clock));
        cita.setNombrePaciente(paciente.getNombreCompleto());
        cita.setNombreMedico(medico.getNombreCompleto());
        cita.setNombreEspecialidad(medico.getNombreEspecialidad());
        cita.setCodigoConsultorio(medico.getCodigoConsultorio());

        // 2.a barrera (BD): UNIQUE (id_medico, fecha, hora_inicio, slot_activo)
        citaDao.insertar(cita);

        log.info("Cita {} registrada: medico={}, fecha={} {}, canal={}", cita.getCodigo(), medico.getId(),
                cita.getFecha(), cita.getHoraInicio(), cita.getCanal());
        metricas.citaReservada(medico.getNombreEspecialidad());
        notificacionService.enviarConfirmacion(cita, paciente.getCorreo());
        return cita;
    }

    @Override
    public void cancelarPorPaciente(Long idCita, Long idPaciente, String motivo) {
        Cita cita = citaDelPaciente(idCita, idPaciente);
        cita.cancelar(motivo, LocalDateTime.now(clock)); // RN02 vive en la entidad
        citaDao.actualizarEstado(cita);
        log.info("Cita {} cancelada por el paciente", cita.getCodigo());
        metricas.citaCancelada();
        pacienteDao.buscarPorId(idPaciente)
                .ifPresent(p -> notificacionService.enviarCancelacion(cita, p.getCorreo()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cita> citasDelPaciente(Long idPaciente) {
        return citaDao.listarPorPaciente(idPaciente);
    }

    @Override
    @Transactional(readOnly = true)
    public Cita citaDelPaciente(Long idCita, Long idPaciente) {
        // Si la cita es de otro paciente se responde "no encontrada" para no revelar que existe (IDOR)
        return citaDao.buscarPorId(idCita)
                .filter(c -> c.getIdPaciente().equals(idPaciente))
                .orElseThrow(() -> new RecursoNoEncontradoException("Cita no encontrada"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cita> agendaDelMedico(Long idMedico, LocalDate fecha) {
        return citaDao.listarPorMedicoYFecha(idMedico, fecha);
    }

    @Override
    public void marcarAtendida(Long idCita, Long idMedico) {
        Cita cita = citaDelMedicoParaCerrar(idCita, idMedico);
        cita.marcarAtendida();
        citaDao.actualizarEstado(cita);
    }

    @Override
    public void marcarNoAsistio(Long idCita, Long idMedico) {
        Cita cita = citaDelMedicoParaCerrar(idCita, idMedico);
        cita.marcarNoAsistio();
        citaDao.actualizarEstado(cita);
    }

    @Override
    public Cita reprogramar(Long idCita, Long idPaciente, LocalDate fecha, LocalTime hora, Long idUsuarioRegistro) {
        Preconditions.checkArgument(fecha != null && hora != null, "Elige la nueva fecha y hora");
        Cita actual = citaDelPaciente(idCita, idPaciente);
        if (actual.getFecha().equals(fecha) && actual.getHoraInicio().equals(hora)) {
            throw new ReglaNegocioException("Elige un horario distinto al actual");
        }
        // RN02 vive en la entidad; al pasar a REPROGRAMADA el bloque anterior queda libre
        actual.reprogramar(LocalDateTime.now(clock));
        citaDao.actualizarEstado(actual);
        // Si la nueva reserva falla, @Transactional revierte tambien el cambio de estado
        Cita nueva = reservar(new SolicitudReserva(idPaciente, actual.getIdMedico(), fecha, hora,
                "Reprogramada de " + actual.getCodigo(), actual.getCanal(), idUsuarioRegistro));
        log.info("Cita {} reprogramada como {}", actual.getCodigo(), nueva.getCodigo());
        metricas.citaReprogramada();
        return nueva;
    }

    @Override
    public Cita reservarEnRecepcion(String dni, Long idMedico, LocalDate fecha, LocalTime hora, String motivo,
                                   boolean telefonica, Long idUsuarioRegistro) {
        Paciente paciente = pacienteDao.buscarPorDni(StringUtils.trimToEmpty(dni))
                .orElseThrow(() -> new ReglaNegocioException("No hay un paciente registrado con ese DNI"));
        return reservar(new SolicitudReserva(paciente.getId(), idMedico, fecha, hora, StringUtils.trimToNull(motivo),
                telefonica ? CanalReserva.TELEFONO : CanalReserva.PRESENCIAL, idUsuarioRegistro));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cita> citasDelDia(LocalDate fecha) {
        return citaDao.listarPorFecha(fecha);
    }

    @Override
    @Transactional(readOnly = true)
    public int enviarRecordatorios() {
        LocalDateTime desde = LocalDateTime.now(clock).plusHours(23);
        LocalDateTime hasta = desde.plusHours(1);
        int enviados = 0;
        for (LocalDate dia : desde.toLocalDate().datesUntil(hasta.toLocalDate().plusDays(1)).toList()) {
            for (Cita c : citaDao.listarPorFecha(dia)) {
                boolean enVentana = !c.inicio().isBefore(desde) && c.inicio().isBefore(hasta);
                if (c.getEstado().esVigente() && enVentana) {
                    Optional<String> correo = pacienteDao.buscarPorId(c.getIdPaciente())
                            .map(Paciente::getCorreo).filter(StringUtils::isNotBlank);
                    if (correo.isPresent()) {
                        notificacionService.enviarRecordatorio(c, correo.get());
                        enviados++;
                    }
                }
            }
        }
        return enviados;
    }

    @Override
    public int marcarNoAsistidasDelDia() {
        LocalDateTime ahora = LocalDateTime.now(clock);
        int marcadas = 0;
        for (Cita c : citaDao.listarPorFecha(ahora.toLocalDate())) {
            if (c.vencidaSinCerrar(ahora)) {
                c.marcarNoAsistio();
                citaDao.actualizarEstado(c);
                marcadas++;
            }
        }
        return marcadas;
    }

    private Cita citaDelMedicoParaCerrar(Long idCita, Long idMedico) {
        Cita cita = citaDao.buscarPorId(idCita)
                .filter(c -> c.getIdMedico().equals(idMedico))
                .orElseThrow(() -> new RecursoNoEncontradoException("Cita no encontrada en su agenda"));
        if (cita.getFecha().isAfter(LocalDate.now(clock))) {
            throw new ReglaNegocioException("No se puede cerrar una cita de una fecha futura");
        }
        return cita;
    }
}
