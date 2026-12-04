package pe.clinicasantaelena.citas.service;

import pe.clinicasantaelena.citas.dto.HorarioForm;
import pe.clinicasantaelena.citas.dto.MedicoForm;
import pe.clinicasantaelena.citas.model.Consultorio;
import pe.clinicasantaelena.citas.model.Horario;
import pe.clinicasantaelena.citas.model.Medico;

import java.util.List;

/**
 * Mantenimiento de catalogos por el administrador (RF09): medicos y horarios.
 * Se separa de {@link CatalogoService} (consultas del paciente) para respetar SRP e ISP.
 */
public interface CatalogoAdminService {

    /** @return todos los medicos */
    List<Medico> medicos();

    /** @param id medico @return el medico */
    Medico medico(Long id);

    /** @return consultorios disponibles */
    List<Consultorio> consultorios();

    /**
     * Registra un medico con su cuenta de acceso (rol MEDICO).
     *
     * @param form datos del formulario P09
     * @return el medico creado
     */
    Medico registrarMedico(MedicoForm form);

    /** @param id medico @param form datos editables */
    void actualizarMedico(Long id, MedicoForm form);

    /**
     * Activa o desactiva un medico. No se desactiva si tiene citas vigentes desde hoy.
     *
     * @param id     medico
     * @param activo nuevo estado
     */
    void cambiarEstadoMedico(Long id, boolean activo);

    /** @param idMedico medico @return sus turnos semanales */
    List<Horario> horariosDe(Long idMedico);

    /**
     * Agrega un turno validando RN06 (duraciones permitidas) y que no se cruce con otro turno activo.
     *
     * @param form datos del formulario P10
     * @return el horario creado
     */
    Horario agregarHorario(HorarioForm form);

    /** @param idHorario horario @param activo nuevo estado */
    void cambiarEstadoHorario(Long idHorario, boolean activo);
}
