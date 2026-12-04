package pe.clinicasantaelena.citas.model;

/**
 * Consultorio fisico de la clinica (catalogo de solo lectura para asignar medicos).
 *
 * @param id     identificador
 * @param codigo codigo visible, por ejemplo {@code C-101}
 * @param piso   piso donde se ubica
 */
public record Consultorio(Long id, String codigo, int piso) {
}
