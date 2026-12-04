package pe.clinicasantaelena.citas.report;

import pe.clinicasantaelena.citas.dto.FilaReporte;

import java.time.LocalDate;
import java.util.List;

/**
 * Estrategia de exportacion de reportes. Agregar un formato nuevo (por ejemplo PDF o CSV) solo requiere
 * crear otra implementacion: no se modifica el controlador (principio abierto/cerrado, OCP).
 */
public interface ReporteExporter {

    /** @return clave del formato usada en la URL ({@code xlsx}, {@code pdf}) */
    String formato();

    /** @return tipo MIME del archivo */
    String contentType();

    /**
     * Exporta un reporte con su titulo y el nombre de la primera columna.
     *
     * @param titulo       titulo del reporte (por ejemplo "R02 Ausentismo por especialidad")
     * @param columnaGrupo encabezado de la primera columna ("Especialidad" o "Médico")
     * @param filas        datos del reporte
     * @param desde        fecha inicial del filtro
     * @param hasta        fecha final del filtro
     * @return contenido del archivo
     */
    byte[] exportar(String titulo, String columnaGrupo, List<FilaReporte> filas, LocalDate desde, LocalDate hasta);

    /**
     * Atajo para el reporte R01.
     *
     * @param filas datos del reporte
     * @param desde fecha inicial del filtro
     * @param hasta fecha final del filtro
     * @return contenido del archivo
     */
    default byte[] exportar(List<FilaReporte> filas, LocalDate desde, LocalDate hasta) {
        return exportar("R01 Citas por especialidad y estado", "Especialidad", filas, desde, hasta);
    }
}
