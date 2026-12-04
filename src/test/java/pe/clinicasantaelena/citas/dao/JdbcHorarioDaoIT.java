package pe.clinicasantaelena.citas.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import pe.clinicasantaelena.citas.dao.jdbc.JdbcHorarioDao;
import pe.clinicasantaelena.citas.model.Horario;

import java.time.DayOfWeek;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas de integracion de {@code JdbcHorarioDao} (agenda y catalogos). */
@Import({JdbcHorarioDao.class})
class JdbcHorarioDaoIT extends BaseDaoIT {

    @Autowired
    private HorarioDao dao;

    @Test
    @DisplayName("IT-DAO-07: lista los turnos activos del médico por día de la semana")
    void listaPorMedicoYDia() {
        assertThat(dao.listarPorMedicoYDia(1L, DayOfWeek.MONDAY))
                .singleElement()
                .satisfies(h -> {
                    assertThat(h.getHoraInicio()).isEqualTo(LocalTime.of(8, 0));
                    assertThat(h.generarBloques()).hasSize(12);
                });
        assertThat(dao.diasDeAtencion(1L)).containsExactly(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.THURSDAY);
    }

    @Test
    @DisplayName("IT-DAO-08: un turno desactivado deja de ofrecer bloques (P10)")
    void turnoDesactivadoNoSeLista() {
        Long id = dao.insertar(new Horario(1L, DayOfWeek.FRIDAY, LocalTime.of(14, 0), LocalTime.of(16, 0), 30));
        assertThat(dao.listarPorMedicoYDia(1L, DayOfWeek.FRIDAY)).hasSize(1);

        dao.cambiarActivo(id, false);
        assertThat(dao.listarPorMedicoYDia(1L, DayOfWeek.FRIDAY)).isEmpty();
        assertThat(dao.listarPorMedico(1L)).hasSize(4);
    }
}
