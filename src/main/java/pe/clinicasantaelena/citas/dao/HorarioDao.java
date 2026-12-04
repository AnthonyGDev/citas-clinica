package pe.clinicasantaelena.citas.dao;

import pe.clinicasantaelena.citas.model.Horario;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

/** Patron DAO para {@link Horario}. */
public interface HorarioDao {

    /**
     * @param idMedico medico
     * @param dia      dia de la semana
     * @return horarios activos del medico ese dia
     */
    List<Horario> listarPorMedicoYDia(Long idMedico, DayOfWeek dia);

    /** @param idMedico medico @return dias de la semana en que atiende */
    List<DayOfWeek> diasDeAtencion(Long idMedico);

    /** @param idMedico medico @return todos sus horarios, activos e inactivos (P10) */
    List<Horario> listarPorMedico(Long idMedico);

    /** @param id horario @return el horario, si existe */
    Optional<Horario> buscarPorId(Long id);

    /** @param horario horario nuevo @return id generado */
    Long insertar(Horario horario);

    /** @param id horario @param activo nuevo estado */
    void cambiarActivo(Long id, boolean activo);

    /** @return numero de horarios activos para un dia de la semana (indicador de salud) */
    int contarActivosPorDia(DayOfWeek dia);
}
