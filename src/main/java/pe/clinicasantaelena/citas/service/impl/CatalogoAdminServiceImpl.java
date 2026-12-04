package pe.clinicasantaelena.citas.service.impl;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.clinicasantaelena.citas.dao.CitaDao;
import pe.clinicasantaelena.citas.dao.ConsultorioDao;
import pe.clinicasantaelena.citas.dao.HorarioDao;
import pe.clinicasantaelena.citas.dao.MedicoDao;
import pe.clinicasantaelena.citas.dao.UsuarioDao;
import pe.clinicasantaelena.citas.dto.HorarioForm;
import pe.clinicasantaelena.citas.dto.MedicoForm;
import pe.clinicasantaelena.citas.exception.RecursoNoEncontradoException;
import pe.clinicasantaelena.citas.exception.ReglaNegocioException;
import pe.clinicasantaelena.citas.model.Consultorio;
import pe.clinicasantaelena.citas.model.EstadoUsuario;
import pe.clinicasantaelena.citas.model.Horario;
import pe.clinicasantaelena.citas.model.Medico;
import pe.clinicasantaelena.citas.model.Rol;
import pe.clinicasantaelena.citas.model.Usuario;
import pe.clinicasantaelena.citas.service.CatalogoAdminService;
import pe.clinicasantaelena.citas.util.PoliticaContrasena;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Implementacion de {@link CatalogoAdminService}. */
@Service
@Transactional
public class CatalogoAdminServiceImpl implements CatalogoAdminService {

    private static final Logger log = LoggerFactory.getLogger(CatalogoAdminServiceImpl.class);

    private final MedicoDao medicoDao;
    private final HorarioDao horarioDao;
    private final CitaDao citaDao;
    private final UsuarioDao usuarioDao;
    private final ConsultorioDao consultorioDao;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    /**
     * @param medicoDao       medicos
     * @param horarioDao      horarios
     * @param citaDao         citas (para validar citas futuras)
     * @param usuarioDao      cuentas de acceso
     * @param consultorioDao  consultorios
     * @param passwordEncoder BCrypt
     * @param clock           reloj
     */
    public CatalogoAdminServiceImpl(MedicoDao medicoDao, HorarioDao horarioDao, CitaDao citaDao, UsuarioDao usuarioDao,
                                    ConsultorioDao consultorioDao, PasswordEncoder passwordEncoder, Clock clock) {
        this.medicoDao = medicoDao;
        this.horarioDao = horarioDao;
        this.citaDao = citaDao;
        this.usuarioDao = usuarioDao;
        this.consultorioDao = consultorioDao;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Medico> medicos() {
        return medicoDao.listarTodos();
    }

    @Override
    @Transactional(readOnly = true)
    public Medico medico(Long id) {
        return medicoDao.buscarPorId(id).orElseThrow(() -> new RecursoNoEncontradoException("Médico no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Consultorio> consultorios() {
        return consultorioDao.listar();
    }

    @Override
    public Medico registrarMedico(MedicoForm form) {
        String correo = StringUtils.trimToEmpty(form.getCorreo()).toLowerCase(Locale.ROOT);
        String cmp = StringUtils.trimToEmpty(form.getCmp());
        if (usuarioDao.existeCorreo(correo)) {
            throw new ReglaNegocioException("Ya existe una cuenta con ese correo");
        }
        if (medicoDao.listarTodos().stream().anyMatch(m -> cmp.equals(m.getCmp()))) {
            throw new ReglaNegocioException("Ya existe un médico con el CMP " + cmp);
        }
        List<String> errores = PoliticaContrasena.validar(form.getPassword(), cmp);
        if (!errores.isEmpty()) {
            throw new ReglaNegocioException("Contraseña inicial insegura: " + String.join(", ", errores));
        }
        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        usuario.setRol(Rol.MEDICO);
        usuario.setEstado(EstadoUsuario.ACTIVO);
        Long idUsuario = usuarioDao.insertar(usuario);

        Medico m = new Medico();
        m.setIdUsuario(idUsuario);
        m.setCmp(cmp);
        m.setCorreo(correo);
        copiar(form, m);
        medicoDao.insertar(m);
        log.info("Medico registrado: id={}, cmp={}", m.getId(), cmp);
        return m;
    }

    @Override
    public void actualizarMedico(Long id, MedicoForm form) {
        Medico m = medico(id);
        copiar(form, m);
        medicoDao.actualizar(m);
    }

    @Override
    public void cambiarEstadoMedico(Long id, boolean activo) {
        Medico m = medico(id);
        if (!activo) {
            int futuras = citaDao.contarVigentesDesde(id, LocalDate.now(clock));
            if (futuras > 0) {
                throw new ReglaNegocioException(m.getNombreCompleto() + " tiene " + futuras
                        + " citas vigentes. Reprográmalas antes de desactivarlo.");
            }
        }
        medicoDao.cambiarActivo(id, activo);
        log.info("Medico {} {}", id, activo ? "activado" : "desactivado");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Horario> horariosDe(Long idMedico) {
        return idMedico == null ? List.of() : horarioDao.listarPorMedico(idMedico);
    }

    @Override
    public Horario agregarHorario(HorarioForm form) {
        medico(form.getIdMedico());
        Horario nuevo;
        try {
            // El constructor valida con Guava Preconditions: fin > inicio y RN06
            nuevo = new Horario(form.getIdMedico(), form.getDia(), form.getHoraInicio(), form.getHoraFin(),
                    form.getDuracionMin() == null ? 0 : form.getDuracionMin());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ReglaNegocioException(e.getMessage());
        }
        boolean cruce = horarioDao.listarPorMedico(form.getIdMedico()).stream()
                .filter(h -> h.isActivo() && h.getDiaSemana() == nuevo.getDiaSemana())
                .anyMatch(h -> nuevo.getHoraInicio().isBefore(h.getHoraFin())
                        && h.getHoraInicio().isBefore(nuevo.getHoraFin()));
        if (cruce) {
            throw new ReglaNegocioException("El turno se cruza con otro turno del mismo día");
        }
        horarioDao.insertar(nuevo);
        return nuevo;
    }

    @Override
    public void cambiarEstadoHorario(Long idHorario, boolean activo) {
        horarioDao.buscarPorId(idHorario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Horario no encontrado"));
        horarioDao.cambiarActivo(idHorario, activo);
    }

    private static void copiar(MedicoForm form, Medico m) {
        m.setNombres(StringUtils.normalizeSpace(form.getNombres()));
        m.setApellidos(StringUtils.normalizeSpace(form.getApellidos()));
        m.setTelefono(StringUtils.trimToNull(form.getTelefono()));
        m.setIdEspecialidad(form.getIdEspecialidad());
        m.setIdConsultorio(form.getIdConsultorio());
    }
}
