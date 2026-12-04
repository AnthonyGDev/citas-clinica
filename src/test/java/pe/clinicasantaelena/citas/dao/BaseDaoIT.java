package pe.clinicasantaelena.citas.dao;

import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Base de las pruebas de integracion de la capa DAO: levanta solo JDBC (cada clase importa sus DAO)
 * contra una base H2 en modo MySQL con el esquema y los datos de {@code schema-h2.sql} / {@code data-h2.sql}.
 * Cada prueba corre en una transaccion que se revierte al terminar.
 */
@JdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:it_${random.uuid};MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1")
abstract class BaseDaoIT {
}
