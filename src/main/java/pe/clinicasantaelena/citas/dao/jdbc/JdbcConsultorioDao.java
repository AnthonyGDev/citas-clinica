package pe.clinicasantaelena.citas.dao.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.clinicasantaelena.citas.dao.ConsultorioDao;
import pe.clinicasantaelena.citas.model.Consultorio;

import java.util.List;

/** Implementacion JDBC de {@link ConsultorioDao}. */
@Repository
public class JdbcConsultorioDao implements ConsultorioDao {

    private final JdbcTemplate jdbc;

    /** @param jdbc plantilla JDBC */
    public JdbcConsultorioDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Consultorio> listar() {
        return jdbc.query("SELECT id_consultorio, codigo, piso FROM consultorio ORDER BY codigo",
                (rs, n) -> new Consultorio(rs.getLong("id_consultorio"), rs.getString("codigo"), rs.getInt("piso")));
    }
}
