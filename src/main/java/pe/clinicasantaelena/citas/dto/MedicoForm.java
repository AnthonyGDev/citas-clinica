package pe.clinicasantaelena.citas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Formulario de alta y edicion de medicos (P09, RF09). */
public class MedicoForm {

    @NotBlank(message = "Ingresa los nombres")
    @Size(max = 80)
    private String nombres;

    @NotBlank(message = "Ingresa los apellidos")
    @Size(max = 80)
    private String apellidos;

    @NotBlank(message = "Ingresa el CMP")
    @Pattern(regexp = "\\d{6}", message = "El CMP tiene 6 dígitos")
    private String cmp;

    @Pattern(regexp = "^$|9\\d{8}", message = "El celular debe tener 9 dígitos y empezar con 9")
    private String telefono;

    @NotBlank(message = "Ingresa el correo institucional")
    @Email(message = "Correo no válido")
    @Size(max = 120)
    private String correo;

    @NotNull(message = "Elige la especialidad")
    private Long idEspecialidad;

    @NotNull(message = "Elige el consultorio")
    private Long idConsultorio;

    /** Contrasena inicial: solo se usa al registrar; el medico la cambia luego. */
    private String password;

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCmp() { return cmp; }
    public void setCmp(String cmp) { this.cmp = cmp; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public Long getIdEspecialidad() { return idEspecialidad; }
    public void setIdEspecialidad(Long idEspecialidad) { this.idEspecialidad = idEspecialidad; }
    public Long getIdConsultorio() { return idConsultorio; }
    public void setIdConsultorio(Long idConsultorio) { this.idConsultorio = idConsultorio; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
