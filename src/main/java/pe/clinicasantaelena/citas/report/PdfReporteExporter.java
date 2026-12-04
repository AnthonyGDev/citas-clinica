package pe.clinicasantaelena.citas.report;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;
import pe.clinicasantaelena.citas.dto.FilaReporte;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Exporta los reportes R01 a R03 a PDF con OpenPDF. Es una nueva estrategia de
 * {@link ReporteExporter}: el controlador la descubre sola, sin modificarse (OCP).
 */
@Component
public class PdfReporteExporter implements ReporteExporter {

    private static final Color PRIMARIO = new Color(0x0A, 0x3D, 0x45);
    private static final Color FILA_PAR = new Color(0xF4, 0xF8, 0xF8);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] COLUMNAS = {"Atendidas", "No asistió", "Canceladas", "Vigentes", "Total", "% Aus."};

    @Override
    public String formato() {
        return "pdf";
    }

    @Override
    public String contentType() {
        return "application/pdf";
    }

    @Override
    public byte[] exportar(String titulo, String columnaGrupo, List<FilaReporte> filas, LocalDate desde,
                           LocalDate hasta) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
        try {
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(new Paragraph("Clínica Santa Elena — " + titulo,
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, PRIMARIO)));
            doc.add(new Paragraph("Periodo: " + desde.format(FMT) + " al " + hasta.format(FMT),
                    FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY)));
            doc.add(new Paragraph(" "));

            PdfPTable tabla = new PdfPTable(new float[]{4f, 1.3f, 1.3f, 1.3f, 1.3f, 1.2f, 1.2f});
            tabla.setWidthPercentage(100);
            tabla.setHeaderRows(1);
            Font cabecera = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            agregar(tabla, columnaGrupo, cabecera, PRIMARIO, Element.ALIGN_LEFT);
            for (String c : COLUMNAS) {
                agregar(tabla, c, cabecera, PRIMARIO, Element.ALIGN_RIGHT);
            }

            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
            long[] totales = new long[5];
            int i = 0;
            for (FilaReporte f : filas) {
                Color fondo = i++ % 2 == 0 ? Color.WHITE : FILA_PAR;
                long[] valores = {f.getAtendidas(), f.getNoAsistio(), f.getCanceladas(), f.getVigentes(), f.getTotal()};
                agregar(tabla, f.getEspecialidad(), normal, fondo, Element.ALIGN_LEFT);
                for (int k = 0; k < valores.length; k++) {
                    totales[k] += valores[k];
                    agregar(tabla, String.valueOf(valores[k]), normal, fondo, Element.ALIGN_RIGHT);
                }
                agregar(tabla, f.getPorcentajeAusentismo().toPlainString(), normal, fondo, Element.ALIGN_RIGHT);
            }

            Font negrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            FilaReporte total = new FilaReporte("TOTAL", totales[0], totales[1], totales[2], totales[3]);
            agregar(tabla, "TOTAL", negrita, Color.WHITE, Element.ALIGN_LEFT);
            for (long t : totales) {
                agregar(tabla, String.valueOf(t), negrita, Color.WHITE, Element.ALIGN_RIGHT);
            }
            agregar(tabla, total.getPorcentajeAusentismo().toPlainString(), negrita, Color.WHITE, Element.ALIGN_RIGHT);
            doc.add(tabla);

            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("% Ausentismo = no asistió / (atendidas + no asistió) × 100. Meta institucional: 10 % como máximo.",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, Color.DARK_GRAY)));
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo generar el PDF", e);
        } finally {
            if (doc.isOpen()) {
                doc.close();
            }
        }
        return out.toByteArray();
    }

    private static void agregar(PdfPTable tabla, String texto, Font fuente, Color fondo, int alineacion) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fuente));
        celda.setBackgroundColor(fondo);
        celda.setHorizontalAlignment(alineacion);
        celda.setPadding(5);
        celda.setBorderColor(new Color(0xCF, 0xDC, 0xDD));
        tabla.addCell(celda);
    }
}
