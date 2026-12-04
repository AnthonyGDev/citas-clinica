package pe.clinicasantaelena.citas.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import pe.clinicasantaelena.citas.dao.HorarioDao;
import pe.clinicasantaelena.citas.model.Horario;

import java.sql.PreparedStatement;
import java.sql.Time;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC de {@link HorarioDao}. El dia se guarda como numero ISO (1 = lunes ... 7 = domingo).
 */
@Repository
public class JdbcHorarioDao implements HorarioDao {

    private static final String SELECT = "SELECT id_horario, id_medico, dia_semana, hora_inicio, hora_fin, "
            + "duracion_min, activo FROM horario ";

    private static final RowMapper<Horario> MAPPER = (rs, n) -> {
        Horario h = new Horario();
        h.setId(rs.getLong("id_horario"));
        h.setIdMedico(rs.getLong("id_medico"));
        h.setDiaSemana(DayOfWeek.of(rs.getInt("dia_semana")));
        h.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
        h.setHoraFin(rs.getTime("hora_fin").toLocalTime());
        h.setDuracionMin(rs.getInt("duracion_min"));
        h.setActivo(rs.getBoolean("activo"));
        return h;
    };

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC */
    public JdbcHorarioDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Horario> listarPorMedicoYDia(Long idMedico, DayOfWeek dia) {
        return jdbc.query(SELECT + "WHERE id_medico = ? AND dia_semana = ? AND activo = TRUE ORDER BY hora_inicio",
                MAPPER, idMedico, dia.getValue());
    }

    @Override
    public List<DayOfWeek> diasDeAtencion(Long idMedico) {
        return jdbc.queryForList("SELECT DISTINCT dia_semana FROM horario WHERE id_medico = ? AND activo = TRUE "
                + "ORDER BY dia_semana", Integer.class, idMedico).stream().map(DayOfWeek::of).toList();
    }

    @Override
    public List<Horario> listarPorMedico(Long idMedico) {
        return jdbc.query(SELECT + "WHERE id_medico = ? ORDER BY dia_semana, hora_inicio", MAPPER, idMedico);
    }

    @Override
    public Optional<Horario> buscarPorId(Long id) {
        return jdbc.query(SELECT + "WHERE id_horario = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public Long insertar(Horario h) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO horario (id_medico, dia_semana, hora_inicio, hora_fin, duracion_min, activo) "
                            + "VALUES (?, ?, ?, ?, ?, TRUE)", new String[]{"id_horario"});
            ps.setLong(1, h.getIdMedico());
            ps.setInt(2, h.getDiaSemana().getValue());
            ps.setTime(3, Time.valueOf(h.getHoraInicio()));
            ps.setTime(4, Time.valueOf(h.getHoraFin()));
            ps.setInt(5, h.getDuracionMin());
            return ps;
        }, kh);
        Long id = JdbcSupport.idGenerado(kh, "id_horario");
        h.setId(id);
        return id;
    }

    @Override
    public void cambiarActivo(Long id, boolean activo) {
        jdbc.update("UPDATE horario SET activo = ? WHERE id_horario = ?", activo, id);
    }

    @Override
    public int contarActivosPorDia(DayOfWeek dia) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM horario WHERE dia_semana = ? AND activo = TRUE",
                Integer.class, dia.getValue());
        return n == null ? 0 : n;
    }
}
