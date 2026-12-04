package pe.clinicasantaelena.citas.service.impl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;
import pe.clinicasantaelena.citas.model.Cita;
import pe.clinicasantaelena.citas.monitoreo.CitasMetricas;
import pe.clinicasantaelena.citas.service.NotificacionService;
import pe.clinicasantaelena.citas.util.DatosSensibles;

import java.util.Locale;

/**
 * Envio de correos reales por SMTP (RF06) con la plantilla Thymeleaf {@code correo/cita.html} (P12).
 *
 * <p>Se activa con {@code citas.notificaciones.smtp=true} (perfil prod). Un fallo del servidor de correo
 * se registra en el log de notificaciones pero no revierte la reserva: la cita ya es valida aunque el
 * aviso no llegue (el paciente la ve en "Mis citas").</p>
 */
@Service
@ConditionalOnProperty(name = "citas.notificaciones.smtp", havingValue = "true")
public class SmtpNotificacionService implements NotificacionService {

    private static final Logger log = LoggerFactory.getLogger("NOTIFICACIONES");
    private static final Locale ES_PE = Locale.forLanguageTag("es-PE");

    private final JavaMailSender mailSender;
    private final ITemplateEngine plantillas;
    private final String remitente;
    private final String urlSistema;
    private final CitasMetricas metricas;

    /**
     * @param mailSender cliente SMTP configurado con spring.mail.*
     * @param plantillas motor Thymeleaf
     * @param remitente  direccion "De:" de los correos
     * @param urlSistema URL publica para el enlace "Ver mis citas"
     */
    public SmtpNotificacionService(JavaMailSender mailSender, ITemplateEngine plantillas, String remitente,
                                   String urlSistema) {
        this(mailSender, plantillas, remitente, urlSistema, new CitasMetricas(new SimpleMeterRegistry()));
    }

    /**
     * Constructor que usa Spring.
     *
     * @param mailSender cliente SMTP configurado con spring.mail.*
     * @param plantillas motor Thymeleaf
     * @param remitente  direccion "De:" de los correos
     * @param urlSistema URL publica para el enlace "Ver mis citas"
     * @param metricas   cuenta los correos fallidos (notificaciones_fallidas_total)
     */
    @Autowired
    public SmtpNotificacionService(JavaMailSender mailSender, ITemplateEngine plantillas,
                                   @Value("${citas.notificaciones.remitente:citas@clinicasantaelena.pe}") String remitente,
                                   @Value("${citas.notificaciones.url:https://citas.clinicasantaelena.pe}") String urlSistema,
                                   CitasMetricas metricas) {
        this.mailSender = mailSender;
        this.plantillas = plantillas;
        this.remitente = remitente;
        this.urlSistema = urlSistema;
        this.metricas = metricas;
    }

    @Override
    public void enviarConfirmacion(Cita cita, String correo) {
        enviar(correo, "Tu cita " + cita.getCodigo() + " está confirmada", "CONFIRMACION", cita);
    }

    @Override
    public void enviarCancelacion(Cita cita, String correo) {
        enviar(correo, "Tu cita " + cita.getCodigo() + " fue cancelada", "CANCELACION", cita);
    }

    @Override
    public void enviarRecordatorio(Cita cita, String correo) {
        enviar(correo, "Recordatorio: mañana tienes tu cita " + cita.getCodigo(), "RECORDATORIO", cita);
    }

    /**
     * Arma y envia el correo HTML.
     *
     * @return {@code true} si el servidor SMTP acepto el mensaje
     */
    boolean enviar(String para, String asunto, String tipo, Cita cita) {
        try {
            Context ctx = new Context(ES_PE);
            ctx.setVariable("cita", cita);
            ctx.setVariable("tipo", tipo);
            ctx.setVariable("url", urlSistema);
            String html = plantillas.process("correo/cita", ctx);

            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, false, "UTF-8");
            helper.setFrom(remitente);
            helper.setTo(para);
            helper.setSubject(asunto);
            helper.setText(html, true);
            mailSender.send(mensaje);
            log.info("[{}] enviado cita={} para={}", tipo, cita.getCodigo(), DatosSensibles.enmascararCorreo(para));
            return true;
        } catch (MessagingException | MailException e) {
            log.warn("[{}] FALLO cita={} para={} causa={}", tipo, cita.getCodigo(),
                    DatosSensibles.enmascararCorreo(para), e.getClass().getSimpleName());
            metricas.notificacionFallida();
            return false;
        }
    }
}
