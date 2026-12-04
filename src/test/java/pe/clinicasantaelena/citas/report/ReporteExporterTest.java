package pe.clinicasantaelena.citas.report;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.clinicasantaelena.citas.dto.FilaReporte;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de las estrategias de exportacion de reportes (RF10). */
class ReporteExporterTest {

    private static final List<FilaReporte> FILAS = List.of(
            new FilaReporte("Cardiología", 52, 9, 8, 27),
            new FilaReporte("Pediatría", 64, 8, 9, 22));
    private static final LocalDate DESDE = LocalDate.of(2026, 10, 1);
    private static final LocalDate HASTA = LocalDate.of(2026, 11, 30);

    @Test
    @DisplayName("RF10: el Excel lleva el título del reporte, una fila por grupo y la fila de totales con SUM")
    void excelConTotales() throws Exception {
        byte[] xlsx = new ExcelReporteExporter().exportar("R03 Productividad por médico", "Médico", FILAS, DESDE, HASTA);
        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(xlsx))) {
            Sheet hoja = wb.getSheetAt(0);
            assertEquals("Médico", hoja.getRow(3).getCell(0).getStringCellValue());
            assertEquals("Pediatría", hoja.getRow(5).getCell(0).getStringCellValue());
            assertEquals("SUM(B5:B6)", hoja.getRow(6).getCell(1).getCellFormula());
        }
    }

    @Test
    @DisplayName("RF10: el PDF de R02 se genera como documento PDF válido")
    void pdfValido() {
        byte[] pdf = new PdfReporteExporter().exportar("R02 Ausentismo por especialidad", "Especialidad",
                FILAS, DESDE, HASTA);
        assertTrue(pdf.length > 1000);
        assertEquals("%PDF", new String(Arrays.copyOf(pdf, 4), StandardCharsets.US_ASCII));
    }
}
