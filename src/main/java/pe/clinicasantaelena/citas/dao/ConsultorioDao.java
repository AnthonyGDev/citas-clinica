package pe.clinicasantaelena.citas.dao;

import pe.clinicasantaelena.citas.model.Consultorio;

import java.util.List;

/** Patron DAO de solo lectura para el catalogo de {@link Consultorio}. */
public interface ConsultorioDao {

    /** @return consultorios ordenados por codigo */
    List<Consultorio> listar();
}
