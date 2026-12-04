package pe.clinicasantaelena.citas.service;

import pe.clinicasantaelena.citas.dto.SolicitudReserva;
import pe.clinicasantaelena.citas.model.Cita;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Casos de uso de citas (RF04, RF05, RF06, RF07, RF08). */
public interface CitaService {

    /** @param solicitud datos de la reserva @return la cita registrada con su codigo */
    Cita reservar(SolicitudReserva solicitud);

    /**
     * @param idCita     cita
     * @param idPaciente paciente que solicita (debe ser el duenio)
     * @param motivo     motivo opcional
     */
    void cancelarPorPaciente(Long idCita, Long idPaciente, String motivo);

    /** @param idPaciente paciente @return historial de citas */
    List<Cita> citasDelPaciente(Long idPaciente);

    /** @param idCita cita @param idPaciente duenio @return la cita, validando que le pertenezca */
    Cita citaDelPaciente(Long idCita, Long idPaciente);

    /** @param idMedico medico @param fecha dia @return agenda del dia (HU10) */
    List<Cita> agendaDelMedico(Long idMedico, LocalDate fecha);

    /** @param idCita cita @param idMedico medico que la atiende */
    void marcarAtendida(Long idCita, Long idMedico);

    /** @param idCita cita @param idMedico medico que la atiende */
    void marcarNoAsistio(Long idCita, Long idMedico);

    /**
     * Reprograma una cita propia a otro bloque libre del mismo medico (RF05, RN02).
     * La cita original queda en estado REPROGRAMADA y se crea una nueva con su propio codigo.
     *
     * @param idCita            cita a reprogramar
     * @param idPaciente        paciente duenio de la cita
     * @param fecha             nueva fecha
     * @param hora              nueva hora de inicio
     * @param idUsuarioRegistro usuario que realiza el cambio
     * @return la nueva cita
     */
    Cita reprogramar(Long idCita, Long idPaciente, LocalDate fecha, LocalTime hora, Long idUsuarioRegistro);

    /**
     * Registro presencial o telefonico desde recepcion (pantalla P07, RF04).
     *
     * @param dni               DNI del paciente
     * @param idMedico          medico
     * @param fecha             fecha
     * @param hora              hora de inicio
     * @param motivo            motivo opcional
     * @param telefonica        {@code true} si la solicitud llego por telefono
     * @param idUsuarioRegistro recepcionista que registra
     * @return la cita registrada
     */
    Cita reservarEnRecepcion(String dni, Long idMedico, LocalDate fecha, LocalTime hora, String motivo,
                             boolean telefonica, Long idUsuarioRegistro);

    /** @param fecha dia @return citas de todos los medicos ese dia (vista de recepcion) */
    List<Cita> citasDelDia(LocalDate fecha);

    /**
     * Tarea programada: envia el recordatorio a las citas que empiezan entre 23 y 24 horas
     * desde ahora. Se ejecuta cada hora, por eso cada cita recibe un solo recordatorio (RF06).
     *
     * @return numero de recordatorios enviados
     */
    int enviarRecordatorios();

    /**
     * Tarea programada: las citas de hoy que terminaron y el medico no cerro pasan a NO_ASISTIO,
     * para que el indicador de ausentismo (R02) sea exacto.
     *
     * @return numero de citas actualizadas
     */
    int marcarNoAsistidasDelDia();
}
