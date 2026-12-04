-- =============================================================================
-- Script completo para MySQL 8 (perfil prod). Mismo modelo que schema-h2.sql, con:
--  * columna generada STORED para el indice unico de bloque (RF07)
--  * trigger de auditoria (RN05)
--  * usuarios de BD con minimo privilegio: app_citas (sin DELETE ni DROP) y backup_citas (solo lectura)
-- Uso: sudo mysql < docs/script_bd_mysql.sql   (luego cambiar las contrasenas)
-- =============================================================================
CREATE DATABASE IF NOT EXISTS bd_citas_clinica CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE bd_citas_clinica;

CREATE TABLE usuario (
    id_usuario        BIGINT AUTO_INCREMENT PRIMARY KEY,
    correo            VARCHAR(120) NOT NULL,
    password_hash     CHAR(60)     NOT NULL,
    rol               VARCHAR(20)  NOT NULL,
    estado            VARCHAR(10)  NOT NULL DEFAULT 'ACTIVO',
    intentos_fallidos INT          NOT NULL DEFAULT 0,
    bloqueado_hasta   TIMESTAMP    NULL,
    fecha_registro    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuario_correo UNIQUE (correo),
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('PACIENTE','RECEPCIONISTA','MEDICO','ADMINISTRADOR')),
    CONSTRAINT ck_usuario_estado CHECK (estado IN ('ACTIVO','INACTIVO'))
) ENGINE=InnoDB;

CREATE TABLE paciente (
    id_paciente          BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_usuario           BIGINT       NULL,
    dni                  CHAR(8)      NOT NULL,
    nombres              VARCHAR(80)  NOT NULL,
    apellidos            VARCHAR(80)  NOT NULL,
    telefono             VARCHAR(15)  NULL,
    correo               VARCHAR(120) NULL,
    fecha_nacimiento     DATE         NULL,
    consentimiento_datos BOOLEAN      NOT NULL DEFAULT FALSE,
    fecha_consentimiento TIMESTAMP    NULL,
    CONSTRAINT uq_paciente_dni UNIQUE (dni),
    CONSTRAINT uq_paciente_usuario UNIQUE (id_usuario),
    CONSTRAINT ck_paciente_dni CHECK (REGEXP_LIKE(dni, '^[0-9]{8}$')),
    CONSTRAINT fk_paciente_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE=InnoDB;

CREATE TABLE especialidad (
    id_especialidad BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(60)  NOT NULL,
    descripcion     VARCHAR(200) NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_especialidad_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

CREATE TABLE consultorio (
    id_consultorio BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo         VARCHAR(10) NOT NULL,
    piso           INT         NOT NULL,
    CONSTRAINT uq_consultorio_codigo UNIQUE (codigo)
) ENGINE=InnoDB;

CREATE TABLE medico (
    id_medico       BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_usuario      BIGINT       NOT NULL,
    id_especialidad BIGINT       NOT NULL,
    id_consultorio  BIGINT       NOT NULL,
    cmp             CHAR(6)      NOT NULL,
    nombres         VARCHAR(80)  NOT NULL,
    apellidos       VARCHAR(80)  NOT NULL,
    telefono        VARCHAR(15)  NULL,
    correo          VARCHAR(120) NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_medico_cmp UNIQUE (cmp),
    CONSTRAINT uq_medico_usuario UNIQUE (id_usuario),
    CONSTRAINT fk_medico_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT fk_medico_especialidad FOREIGN KEY (id_especialidad) REFERENCES especialidad (id_especialidad),
    CONSTRAINT fk_medico_consultorio FOREIGN KEY (id_consultorio) REFERENCES consultorio (id_consultorio)
) ENGINE=InnoDB;

CREATE TABLE horario (
    id_horario   BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_medico    BIGINT  NOT NULL,
    dia_semana   TINYINT NOT NULL,
    hora_inicio  TIME    NOT NULL,
    hora_fin     TIME    NOT NULL,
    duracion_min INT     NOT NULL,
    activo       BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_horario_dia CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT ck_horario_rango CHECK (hora_fin > hora_inicio),
    CONSTRAINT ck_horario_duracion CHECK (duracion_min IN (15, 20, 30, 45, 60)),
    CONSTRAINT fk_horario_medico FOREIGN KEY (id_medico) REFERENCES medico (id_medico) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE auditoria (
    id_auditoria BIGINT AUTO_INCREMENT PRIMARY KEY,
    tabla        VARCHAR(30)  NOT NULL,
    id_registro  BIGINT       NOT NULL,
    accion       VARCHAR(20)  NOT NULL,
    detalle      VARCHAR(255) NULL,
    fecha        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE cita (
    id_cita             BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo              CHAR(10)     NOT NULL,
    id_paciente         BIGINT       NOT NULL,
    id_medico           BIGINT       NOT NULL,
    id_consultorio      BIGINT       NOT NULL,
    fecha               DATE         NOT NULL,
    hora_inicio         TIME         NOT NULL,
    hora_fin            TIME         NOT NULL,
    estado              VARCHAR(15)  NOT NULL DEFAULT 'CONFIRMADA',
    canal               VARCHAR(12)  NOT NULL,
    motivo              VARCHAR(255) NULL,
    id_usuario_registro BIGINT       NOT NULL,
    fecha_registro      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- 1 si la cita ocupa el bloque; NULL si fue cancelada o reprogramada (el UNIQUE ignora los NULL)
    slot_activo         TINYINT GENERATED ALWAYS AS
                        (CASE WHEN estado IN ('CANCELADA','REPROGRAMADA') THEN NULL ELSE 1 END) STORED,
    CONSTRAINT uq_cita_codigo UNIQUE (codigo),
    CONSTRAINT uq_cita_bloque UNIQUE (id_medico, fecha, hora_inicio, slot_activo),
    CONSTRAINT ck_cita_horas CHECK (hora_fin > hora_inicio),
    CONSTRAINT ck_cita_estado CHECK (estado IN ('PENDIENTE','CONFIRMADA','ATENDIDA','CANCELADA','NO_ASISTIO','REPROGRAMADA')),
    CONSTRAINT ck_cita_canal CHECK (canal IN ('WEB','PRESENCIAL','TELEFONO')),
    CONSTRAINT fk_cita_paciente FOREIGN KEY (id_paciente) REFERENCES paciente (id_paciente),
    CONSTRAINT fk_cita_medico FOREIGN KEY (id_medico) REFERENCES medico (id_medico),
    CONSTRAINT fk_cita_consultorio FOREIGN KEY (id_consultorio) REFERENCES consultorio (id_consultorio),
    CONSTRAINT fk_cita_usuario FOREIGN KEY (id_usuario_registro) REFERENCES usuario (id_usuario)
) ENGINE=InnoDB;

CREATE INDEX ix_cita_fecha_estado ON cita (fecha, estado);
CREATE INDEX ix_cita_paciente ON cita (id_paciente);

DELIMITER $$
CREATE TRIGGER tr_cita_auditoria_upd AFTER UPDATE ON cita FOR EACH ROW
BEGIN
    IF OLD.estado <> NEW.estado OR OLD.fecha <> NEW.fecha OR OLD.hora_inicio <> NEW.hora_inicio THEN
        INSERT INTO auditoria (tabla, id_registro, accion, detalle)
        VALUES ('cita', NEW.id_cita, 'UPDATE', CONCAT(OLD.estado, ' -> ', NEW.estado));
    END IF;
END$$
DELIMITER ;

-- Catalogos iniciales y cuenta de administrador (contrasena inicial Clinica2026: cambiarla al primer ingreso)
INSERT INTO especialidad (nombre, descripcion) VALUES
  ('Cardiología', 'Diagnóstico y tratamiento de enfermedades del corazón'),
  ('Ginecología', 'Salud de la mujer y control prenatal'),
  ('Medicina General', 'Atención primaria y derivación a especialistas'),
  ('Odontología', 'Salud bucal, limpieza y curaciones'),
  ('Pediatría', 'Atención de niños y adolescentes'),
  ('Traumatología', 'Lesiones de huesos, músculos y articulaciones');
INSERT INTO consultorio (codigo, piso) VALUES ('C-101', 1), ('C-102', 1), ('C-103', 1), ('C-201', 2), ('C-202', 2), ('C-203', 2);
INSERT INTO usuario (correo, password_hash, rol) VALUES
  ('admin@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'ADMINISTRADOR'),
  ('recepcion@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'RECEPCIONISTA');

-- Usuario de la aplicacion: puede leer, insertar y actualizar, pero no borrar ni alterar tablas
CREATE USER IF NOT EXISTS 'app_citas'@'localhost' IDENTIFIED BY 'cambiar_en_produccion';
GRANT SELECT, INSERT, UPDATE ON bd_citas_clinica.* TO 'app_citas'@'localhost';

-- Usuario de backups: solo lectura (lo usa mantenimiento/backup_bd.sh)
CREATE USER IF NOT EXISTS 'backup_citas'@'localhost' IDENTIFIED BY 'cambiar_en_produccion_bk';
GRANT SELECT, LOCK TABLES, SHOW VIEW, TRIGGER, EVENT ON bd_citas_clinica.* TO 'backup_citas'@'localhost';
FLUSH PRIVILEGES;
