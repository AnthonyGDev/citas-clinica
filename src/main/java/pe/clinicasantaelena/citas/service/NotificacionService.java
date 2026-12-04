package pe.clinicasantaelena.citas.service;

import pe.clinicasantaelena.citas.model.Cita;

/**
 * Envio de notificaciones (RF06). Hay dos implementaciones intercambiables (OCP + DIP):
 * {@code SmtpNotificacionService} envia correos reales y {@code LogNotificacionService}
 * solo registra el aviso (desarrollo y pruebas). Se elige con la propiedad
 * {@code citas.notificaciones.smtp}.
 */
public interface NotificacionService {

    /** @param cita cita registrada @param correo destinatario */
    void enviarConfirmacion(Cita cita, String correo);

    /** @param cita cita cancelada @param correo destinatario */
    void enviarCancelacion(Cita cita, String correo);

    /** @param cita cita de manana @param correo destinatario */
    void enviarRecordatorio(Cita cita, String correo);
}
