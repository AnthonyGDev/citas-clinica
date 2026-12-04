package pe.clinicasantaelena.citas.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Datos de la pantalla P07 "Registrar cita en recepcion". Cada seleccion recarga la pagina
 * (igual que P04) y el POST final registra la cita con canal PRESENCIAL o TELEFONO.
 */
public class RecepcionForm {

    private String dni;
    private Long idEspecialidad;
    private Long idMedico;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime hora;

    private String motivo;
    private boolean telefonica;

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public Long getIdEspecialidad() { return idEspecialidad; }
    public void setIdEspecialidad(Long idEspecialidad) { this.idEspecialidad = idEspecialidad; }
    public Long getIdMedico() { return idMedico; }
    public void setIdMedico(Long idMedico) { this.idMedico = idMedico; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public boolean isTelefonica() { return telefonica; }
    public void setTelefonica(boolean telefonica) { this.telefonica = telefonica; }
}
