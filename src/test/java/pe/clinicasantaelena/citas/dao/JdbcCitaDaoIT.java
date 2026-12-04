package pe.clinicasantaelena.citas.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import pe.clinicasantaelena.citas.dao.jdbc.JdbcCitaDao;
import pe.clinicasantaelena.citas.exception.HorarioOcupadoException;
import pe.clinicasantaelena.citas.model.CanalReserva;
import pe.clinicasantaelena.citas.model.Cita;
import pe.clinicasantaelena.citas.model.EstadoCita;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Pruebas de integracion de {@code JdbcCitaDao} contra H2 (segunda barrera de RF07). */
@Import({JdbcCitaDao.class})
class JdbcCitaDaoIT extends BaseDaoIT {

    private static final LocalDate FECHA = LocalDate.of(2027, 3, 4);

    @Autowired
    private CitaDao dao;

    @Test
    @DisplayName("IT-DAO-01: inserta la cita y la recupera con paciente, médico y consultorio")
    void insertaYBusca() {
        Long id = dao.insertar(cita("CSE-900001", 1L, LocalTime.of(9, 0)));

        Cita leida = dao.buscarPorId(id).orElseThrow();
        assertThat(leida.getNombrePaciente()).isEqualTo("María Torres Salas");
        assertThat(leida.getNombreEspecialidad()).isEqualTo("Cardiología");
        assertThat(leida.getCodigoConsultorio()).isEqualTo("C-101");
    }

    @Test
    @DisplayName("IT-DAO-02: el UNIQUE uq_cita_bloque rechaza a un segundo paciente en el mismo bloque")
    void uniqueRechazaBloqueDuplicado() {
        dao.insertar(cita("CSE-900002", 1L, LocalTime.of(9, 20)));
        assertThrows(HorarioOcupadoException.class, () -> dao.insertar(cita("CSE-900003", 2L, LocalTime.of(9, 20))));
    }

    @Test
    @DisplayName("IT-DAO-03: una cita cancelada libera el bloque (slot_activo NULL) y otro paciente puede tomarlo")
    void canceladaLiberaBloque() {
        Cita primera = cita("CSE-900004", 1L, LocalTime.of(9, 40));
        dao.insertar(primera);
        primera.setEstado(EstadoCita.CANCELADA);
        dao.actualizarEstado(primera);

        dao.insertar(cita("CSE-900005", 2L, LocalTime.of(9, 40)));
        assertThat(dao.horasOcupadas(1L, FECHA)).containsExactly(LocalTime.of(9, 40));
        assertThat(dao.listarPorFecha(FECHA)).hasSize(2);
    }

    private static Cita cita(String codigo, Long idPaciente, LocalTime hora) {
        Cita c = new Cita();
        c.setCodigo(codigo);
        c.setIdPaciente(idPaciente);
        c.setIdMedico(1L);
        c.setIdConsultorio(1L);
        c.setFecha(FECHA);
        c.setHoraInicio(hora);
        c.setHoraFin(hora.plusMinutes(20));
        c.setEstado(EstadoCita.CONFIRMADA);
        c.setCanal(CanalReserva.WEB);
        c.setIdUsuarioRegistro(10L);
        return c;
    }
}
