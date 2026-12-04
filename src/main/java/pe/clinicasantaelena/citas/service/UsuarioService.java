package pe.clinicasantaelena.citas.service;

import pe.clinicasantaelena.citas.dto.RegistroPacienteForm;
import pe.clinicasantaelena.citas.model.Paciente;

import java.util.Optional;

/** Casos de uso de cuentas de usuario (RF01, RN04). */
public interface UsuarioService {

    /**
     * Registra un paciente nuevo con su cuenta de acceso.
     *
     * @param form datos del formulario P02
     * @return el paciente creado
     */
    Paciente registrarPaciente(RegistroPacienteForm form);

    /** @param correo correo con el que se intento ingresar */
    void registrarIntentoFallido(String correo);

    /** @param correo correo con el que se ingreso correctamente */
    void registrarIngresoExitoso(String correo);

    /** @param dni DNI ingresado en recepcion @return el paciente, si esta registrado */
    Optional<Paciente> pacientePorDni(String dni);

    /** Tarea programada (RN04). @return numero de cuentas cuyo bloqueo vencio y fueron liberadas */
    int liberarBloqueosVencidos();
}
