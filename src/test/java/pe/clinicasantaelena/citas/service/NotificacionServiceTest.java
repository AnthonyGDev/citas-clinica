package pe.clinicasantaelena.citas.service;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.IContext;
import pe.clinicasantaelena.citas.model.Cita;
import pe.clinicasantaelena.citas.service.impl.SmtpNotificacionService;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas del envio de correos SMTP (RF06) con dobles de prueba de Mockito. */
class NotificacionServiceTest {

    private JavaMailSender mailSender;
    private NotificacionService servicio;
    private Cita cita;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage((Session) null));
        ITemplateEngine plantillas = mock(ITemplateEngine.class);
        when(plantillas.process(eq("correo/cita"), any(IContext.class))).thenReturn("<html>cita</html>");
        servicio = new SmtpNotificacionService(mailSender, plantillas, "citas@clinicasantaelena.pe",
                "https://citas.clinicasantaelena.pe");
        cita = new Cita();
        cita.setCodigo("CSE-100003");
        cita.setFecha(LocalDate.of(2026, 11, 5));
        cita.setHoraInicio(LocalTime.of(9, 0));
    }

    @Test
    @DisplayName("RF06: la confirmación sale por SMTP con el código de la cita en el asunto")
    void enviaConfirmacion() throws Exception {
        MimeMessage mensaje = mailSender.createMimeMessage();
        when(mailSender.createMimeMessage()).thenReturn(mensaje);

        servicio.enviarConfirmacion(cita, "maria.torres@correo.pe");

        verify(mailSender).send(mensaje);
        assertEquals("Tu cita CSE-100003 está confirmada", mensaje.getSubject());
        assertEquals("maria.torres@correo.pe", mensaje.getAllRecipients()[0].toString());
    }

    @Test
    @DisplayName("RF06: si el servidor de correo falla, la reserva no se revierte (no lanza excepción)")
    void falloSmtpNoRompeLaReserva() {
        doThrow(new MailSendException("SMTP caído")).when(mailSender).send(any(MimeMessage.class));
        assertDoesNotThrow(() -> servicio.enviarRecordatorio(cita, "maria.torres@correo.pe"));
    }
}
