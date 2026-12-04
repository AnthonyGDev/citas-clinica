package pe.clinicasantaelena.citas.controller;

import jakarta.validation.Valid;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.clinicasantaelena.citas.dto.HorarioForm;
import pe.clinicasantaelena.citas.dto.MedicoForm;
import pe.clinicasantaelena.citas.exception.ReglaNegocioException;
import pe.clinicasantaelena.citas.model.Horario;
import pe.clinicasantaelena.citas.model.Medico;
import pe.clinicasantaelena.citas.service.CatalogoAdminService;
import pe.clinicasantaelena.citas.service.CatalogoService;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Pantallas P09 (medicos) y P10 (horarios): mantenimiento de catalogos, RF09. */
@Controller
@RequestMapping("/admin")
public class AdminCatalogoController {

    /** Duraciones de bloque permitidas por RN06, para el selector de P10. */
    static final List<Integer> DURACIONES = Horario.DURACIONES_PERMITIDAS.stream().sorted().toList();

    /** Nombre en espanol de cada dia (lunes, martes...). */
    static final Map<DayOfWeek, String> NOMBRES_DIA = new EnumMap<>(DayOfWeek.class);

    static {
        for (DayOfWeek d : DayOfWeek.values()) {
            NOMBRES_DIA.put(d, StringUtils.capitalize(d.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-PE"))));
        }
    }

    private final CatalogoAdminService admin;
    private final CatalogoService catalogoService;

    /**
     * @param admin           mantenimiento de catalogos
     * @param catalogoService especialidades activas
     */
    public AdminCatalogoController(CatalogoAdminService admin, CatalogoService catalogoService) {
        this.admin = admin;
        this.catalogoService = catalogoService;
    }

    /**
     * P09 - listado de medicos con el formulario de alta o edicion.
     *
     * @param editar id del medico a editar (opcional)
     * @param model  modelo
     * @return vista
     */
    @GetMapping("/medicos")
    public String medicos(@RequestParam(required = false) Long editar, Model model) {
        MedicoForm form = new MedicoForm();
        if (editar != null) {
            Medico m = admin.medico(editar);
            form.setNombres(m.getNombres());
            form.setApellidos(m.getApellidos());
            form.setCmp(m.getCmp());
            form.setTelefono(m.getTelefono());
            form.setCorreo(m.getCorreo());
            form.setIdEspecialidad(m.getIdEspecialidad());
            form.setIdConsultorio(m.getIdConsultorio());
        }
        model.addAttribute("form", form);
        model.addAttribute("editar", editar);
        cargarMedicos(model);
        return "admin/medicos";
    }

    /**
     * Alta de medico.
     *
     * @param form   datos
     * @param result errores de validacion
     * @param model  modelo
     * @param ra     mensajes flash
     * @return redireccion o la vista con errores
     */
    @PostMapping("/medicos")
    public String registrar(@Valid @ModelAttribute("form") MedicoForm form, BindingResult result, Model model,
                            RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                Medico m = admin.registrarMedico(form);
                ra.addFlashAttribute("exito", m.getNombreCompleto() + " fue registrado. Ahora agrega sus horarios.");
                return "redirect:/admin/horarios?idMedico=" + m.getId();
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        cargarMedicos(model);
        return "admin/medicos";
    }

    /**
     * Edicion de datos del medico (el CMP y el correo no cambian).
     *
     * @param id     medico
     * @param form   datos
     * @param result errores de validacion
     * @param model  modelo
     * @param ra     mensajes flash
     * @return redireccion o la vista con errores
     */
    @PostMapping("/medicos/{id}")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") MedicoForm form,
                             BindingResult result, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("editar", id);
            cargarMedicos(model);
            return "admin/medicos";
        }
        admin.actualizarMedico(id, form);
        ra.addFlashAttribute("exito", "Datos actualizados.");
        return "redirect:/admin/medicos";
    }

    /**
     * Activa o desactiva un medico.
     *
     * @param id     medico
     * @param activo nuevo estado
     * @param ra     mensajes flash
     * @return redireccion al listado
     */
    @PostMapping("/medicos/{id}/estado")
    public String estadoMedico(@PathVariable Long id, @RequestParam boolean activo, RedirectAttributes ra) {
        try {
            admin.cambiarEstadoMedico(id, activo);
            ra.addFlashAttribute("exito", activo ? "Médico activado." : "Médico desactivado.");
        } catch (ReglaNegocioException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/medicos";
    }

    /**
     * P10 - turnos semanales del medico elegido.
     *
     * @param idMedico medico (opcional)
     * @param model    modelo
     * @return vista
     */
    @GetMapping("/horarios")
    public String horarios(@RequestParam(required = false) Long idMedico, Model model) {
        HorarioForm form = new HorarioForm();
        form.setIdMedico(idMedico);
        model.addAttribute("form", form);
        cargarHorarios(idMedico, model);
        return "admin/horarios";
    }

    /**
     * Agrega un turno.
     *
     * @param form   datos
     * @param result errores de validacion
     * @param model  modelo
     * @param ra     mensajes flash
     * @return redireccion o la vista con errores
     */
    @PostMapping("/horarios")
    public String agregarHorario(@Valid @ModelAttribute("form") HorarioForm form, BindingResult result, Model model,
                                 RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                admin.agregarHorario(form);
                ra.addFlashAttribute("exito", "Turno agregado.");
                return "redirect:/admin/horarios?idMedico=" + form.getIdMedico();
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        cargarHorarios(form.getIdMedico(), model);
        return "admin/horarios";
    }

    /**
     * Activa o desactiva un turno.
     *
     * @param id       horario
     * @param idMedico medico (para volver a su pantalla)
     * @param activo   nuevo estado
     * @return redireccion
     */
    @PostMapping("/horarios/{id}/estado")
    public String estadoHorario(@PathVariable Long id, @RequestParam Long idMedico, @RequestParam boolean activo) {
        admin.cambiarEstadoHorario(id, activo);
        return "redirect:/admin/horarios?idMedico=" + idMedico;
    }

    private void cargarMedicos(Model model) {
        model.addAttribute("medicos", admin.medicos());
        model.addAttribute("especialidades", catalogoService.especialidadesActivas());
        model.addAttribute("consultorios", admin.consultorios());
    }

    private void cargarHorarios(Long idMedico, Model model) {
        model.addAttribute("medicos", admin.medicos());
        model.addAttribute("idMedico", idMedico);
        model.addAttribute("medico", idMedico == null ? null : admin.medico(idMedico));
        model.addAttribute("horarios", admin.horariosDe(idMedico));
        model.addAttribute("dias", DayOfWeek.values());
        model.addAttribute("nombresDia", NOMBRES_DIA);
        model.addAttribute("duraciones", DURACIONES);
    }
}
