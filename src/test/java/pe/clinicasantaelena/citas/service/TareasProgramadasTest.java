package pe.clinicasantaelena.citas.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.clinicasantaelena.citas.mantenimiento.TareasProgramadas;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas de los cron jobs de la aplicacion (mantenimiento). */
class TareasProgramadasTest {

    @Test
    @DisplayName("Mantenimiento: cada tarea programada ejecuta su caso de uso")
    void tareasDelegan() {
        CitaService citas = mock(CitaService.class);
        UsuarioService usuarios = mock(UsuarioService.class);
        when(citas.enviarRecordatorios()).thenReturn(3);
        TareasProgramadas tareas = new TareasProgramadas(citas, usuarios);

        tareas.enviarRecordatorios();
        tareas.marcarNoAsistidas();
        tareas.liberarBloqueosVencidos();

        verify(citas).enviarRecordatorios();
        verify(citas).marcarNoAsistidasDelDia();
        verify(usuarios).liberarBloqueosVencidos();
    }
}
