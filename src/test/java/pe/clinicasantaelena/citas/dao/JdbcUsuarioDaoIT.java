package pe.clinicasantaelena.citas.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import pe.clinicasantaelena.citas.dao.jdbc.JdbcUsuarioDao;
import pe.clinicasantaelena.citas.dao.jdbc.JdbcPacienteDao;
import pe.clinicasantaelena.citas.model.EstadoUsuario;
import pe.clinicasantaelena.citas.model.Rol;
import pe.clinicasantaelena.citas.model.Usuario;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas de integracion de {@code JdbcUsuarioDao} y {@code JdbcPacienteDao}. */
@Import({JdbcUsuarioDao.class, JdbcPacienteDao.class})
class JdbcUsuarioDaoIT extends BaseDaoIT {

    @Autowired
    private UsuarioDao usuarioDao;

    @Autowired
    private PacienteDao pacienteDao;

    @Test
    @DisplayName("IT-DAO-04: busca usuarios por correo con su rol (consulta parametrizada)")
    void buscaPorCorreo() {
        assertThat(usuarioDao.buscarPorCorreo("admin@clinicasantaelena.pe"))
                .hasValueSatisfying(u -> assertThat(u.getRol()).isEqualTo(Rol.ADMINISTRADOR));
        assertThat(usuarioDao.buscarPorCorreo("' OR '1'='1")).isEmpty();
    }

    @Test
    @DisplayName("IT-DAO-05: la tarea de desbloqueo libera solo las cuentas cuyo bloqueo venció (RN04)")
    void liberaBloqueosVencidos() {
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 4, 10, 0);
        Usuario vencido = usuarioDao.buscarPorCorreo("jose.perez@correo.pe").orElseThrow();
        vencido.setBloqueadoHasta(ahora.minusMinutes(1));
        usuarioDao.actualizarControlAcceso(vencido);
        Usuario vigente = usuarioDao.buscarPorCorreo("carmen.diaz@correo.pe").orElseThrow();
        vigente.setBloqueadoHasta(ahora.plusMinutes(10));
        usuarioDao.actualizarControlAcceso(vigente);

        assertThat(usuarioDao.liberarBloqueosVencidos(ahora)).isEqualTo(1);
        assertThat(usuarioDao.buscarPorCorreo("jose.perez@correo.pe").orElseThrow().getBloqueadoHasta()).isNull();
    }

    @Test
    @DisplayName("IT-DAO-06: inserta un usuario y encuentra pacientes por DNI (recepción P07)")
    void insertaYBuscaPorDni() {
        Usuario u = new Usuario();
        u.setCorreo("nuevo@correo.pe");
        u.setPasswordHash("$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje");
        u.setRol(Rol.PACIENTE);
        u.setEstado(EstadoUsuario.ACTIVO);
        assertThat(usuarioDao.insertar(u)).isPositive();
        assertThat(usuarioDao.existeCorreo("nuevo@correo.pe")).isTrue();
        assertThat(pacienteDao.buscarPorDni("61732048"))
                .hasValueSatisfying(p -> assertThat(p.getNombreCompleto()).isEqualTo("Pedro Gutiérrez Silva"));
    }
}
