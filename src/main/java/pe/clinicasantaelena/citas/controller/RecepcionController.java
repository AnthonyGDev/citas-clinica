package pe.clinicasantaelena.citas.controller;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.clinicasantaelena.citas.dto.RecepcionForm;
import pe.clinicasantaelena.citas.exception.ReglaNegocioException;
import pe.clinicasantaelena.citas.model.Cita;
import pe.clinicasantaelena.citas.security.UsuarioAutenticado;
import pe.clinicasantaelena.citas.service.AgendaService;
import pe.clinicasantaelena.citas.service.CatalogoService;
import pe.clinicasantaelena.citas.service.CitaService;
import pe.clinicasantaelena.citas.service.UsuarioService;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Pantalla P07 - registro de citas presenciales y telefonicas (RF04, rol RECEPCIONISTA).
 * Usa los mismos servicios que la reserva web, por lo que aplica las mismas reglas
 * (RN01 bloque libre, RN03 una cita vigente por especialidad, doble barrera RF07).
 */
@Controller
@RequestMapping("/recepcion")
public class RecepcionController {

    private final CatalogoService catalogoService;
    private final AgendaService agendaService;
    private final CitaService citaService;
    private final UsuarioService usuarioService;
    private final Clock clock;

    /**
     * @param catalogoService catalogos
     * @param agendaService   disponibilidad
     * @param citaService     citas
     * @param usuarioService  busqueda de pacientes por DNI
     * @param clock           reloj
     */
    public RecepcionController(CatalogoService catalogoService, AgendaService agendaService,
                               CitaService citaService, UsuarioService usuarioService, Clock clock) {
        this.catalogoService = catalogoService;
        this.agendaService = agendaService;
        this.citaService = citaService;
        this.usuarioService = usuarioService;
        this.clock = clock;
    }

    /**
     * @param form  selecciones actuales
     * @param model modelo
     * @return vista P07
     */
    @GetMapping("/citas")
    public String formulario(@ModelAttribute("form") RecepcionForm form, Model model) {
        cargar(form, model);
        return "recepcion/citas";
    }

    /**
     * Registra la cita.
     *
     * @param form  datos completos
     * @param yo    recepcionista en sesion
     * @param model modelo
     * @param ra    mensajes flash
     * @return redireccion a la misma pantalla con el resultado
     */
    @PostMapping("/citas")
    public String registrar(@ModelAttribute("form") RecepcionForm form, @AuthenticationPrincipal UsuarioAutenticado yo,
                            Model model, RedirectAttributes ra) {
        if (form.getIdMedico() == null || form.getFecha() == null || form.getHora() == null) {
            model.addAttribute("error", "Completa médico, fecha y horario");
            cargar(form, model);
            return "recepcion/citas";
        }
        try {
            Cita cita = citaService.reservarEnRecepcion(form.getDni(), form.getIdMedico(), form.getFecha(),
                    form.getHora(), form.getMotivo(), form.isTelefonica(), yo.getIdUsuario());
            ra.addFlashAttribute("exito", "Cita " + cita.getCodigo() + " registrada para " + cita.getNombrePaciente()
                    + ". Se envió la confirmación al correo del paciente.");
            return "redirect:/recepcion/citas";
        } catch (ReglaNegocioException e) {
            model.addAttribute("error", e.getMessage());
            form.setHora(null);
            cargar(form, model);
            return "recepcion/citas";
        }
    }

    private void cargar(RecepcionForm form, Model model) {
        LocalDate hoy = LocalDate.now(clock);
        if (StringUtils.isNotBlank(form.getDni())) {
            usuarioService.pacientePorDni(form.getDni()).ifPresentOrElse(
                    p -> model.addAttribute("paciente", p),
                    () -> model.addAttribute("sinPaciente", true));
        }
        model.addAttribute("hoy", hoy);
        model.addAttribute("especialidades", catalogoService.especialidadesActivas());
        model.addAttribute("medicos", catalogoService.medicosPorEspecialidad(form.getIdEspecialidad()));
        model.addAttribute("bloques", agendaService.bloquesDelDia(form.getIdMedico(), form.getFecha()));
        model.addAttribute("citasHoy", citaService.citasDelDia(hoy));
    }
}
