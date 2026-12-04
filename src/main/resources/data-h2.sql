-- Datos de demostracion (perfil dev). Contrasena de todos los usuarios demo: Clinica2026
-- Las citas de ejemplo se generan al iniciar con DemoDataLoader, relativas a la fecha actual.

INSERT INTO especialidad (id_especialidad, nombre, descripcion) VALUES (1, 'Cardiología', 'Diagnóstico y tratamiento de enfermedades del corazón');
INSERT INTO especialidad (id_especialidad, nombre, descripcion) VALUES (2, 'Ginecología', 'Salud de la mujer y control prenatal');
INSERT INTO especialidad (id_especialidad, nombre, descripcion) VALUES (3, 'Medicina General', 'Atención primaria y derivación a especialistas');
INSERT INTO especialidad (id_especialidad, nombre, descripcion) VALUES (4, 'Odontología', 'Salud bucal, limpieza y curaciones');
INSERT INTO especialidad (id_especialidad, nombre, descripcion) VALUES (5, 'Pediatría', 'Atención de niños y adolescentes');
INSERT INTO especialidad (id_especialidad, nombre, descripcion) VALUES (6, 'Traumatología', 'Lesiones de huesos, músculos y articulaciones');
INSERT INTO consultorio (id_consultorio, codigo, piso) VALUES (1, 'C-101', 1);
INSERT INTO consultorio (id_consultorio, codigo, piso) VALUES (2, 'C-102', 1);
INSERT INTO consultorio (id_consultorio, codigo, piso) VALUES (3, 'C-103', 1);
INSERT INTO consultorio (id_consultorio, codigo, piso) VALUES (4, 'C-201', 2);
INSERT INTO consultorio (id_consultorio, codigo, piso) VALUES (5, 'C-202', 2);
INSERT INTO consultorio (id_consultorio, codigo, piso) VALUES (6, 'C-203', 2);

INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (1, 'admin@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'ADMINISTRADOR');
INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (2, 'lramos@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'MEDICO');
INSERT INTO medico (id_medico, id_usuario, id_especialidad, id_consultorio, cmp, nombres, apellidos, correo) VALUES (1, 2, 1, 1, '045821', 'Luis', 'Ramos Paredes', 'lramos@clinicasantaelena.pe');
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (1, 1, 1, '08:00:00', '12:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (2, 1, 2, '08:00:00', '12:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (3, 1, 4, '08:00:00', '12:00:00', 20);
INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (3, 'aquispe@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'MEDICO');
INSERT INTO medico (id_medico, id_usuario, id_especialidad, id_consultorio, cmp, nombres, apellidos, correo) VALUES (2, 3, 1, 1, '051233', 'Ana', 'Quispe Rojas', 'aquispe@clinicasantaelena.pe');
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (4, 2, 3, '14:00:00', '18:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (5, 2, 5, '14:00:00', '18:00:00', 20);
INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (4, 'cmendoza@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'MEDICO');
INSERT INTO medico (id_medico, id_usuario, id_especialidad, id_consultorio, cmp, nombres, apellidos, correo) VALUES (3, 4, 3, 2, '038742', 'Carlos', 'Mendoza Ríos', 'cmendoza@clinicasantaelena.pe');
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (6, 3, 1, '08:00:00', '13:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (7, 3, 2, '08:00:00', '13:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (8, 3, 3, '08:00:00', '13:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (9, 3, 4, '08:00:00', '13:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (10, 3, 5, '08:00:00', '13:00:00', 20);
INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (5, 'rhuaman@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'MEDICO');
INSERT INTO medico (id_medico, id_usuario, id_especialidad, id_consultorio, cmp, nombres, apellidos, correo) VALUES (4, 5, 5, 3, '047190', 'Rosa', 'Huamán Castillo', 'rhuaman@clinicasantaelena.pe');
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (11, 4, 1, '09:00:00', '13:00:00', 30);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (12, 4, 2, '09:00:00', '13:00:00', 30);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (13, 4, 3, '09:00:00', '13:00:00', 30);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (14, 4, 4, '09:00:00', '13:00:00', 30);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (15, 4, 5, '09:00:00', '13:00:00', 30);
INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (6, 'jsalazar@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'MEDICO');
INSERT INTO medico (id_medico, id_usuario, id_especialidad, id_consultorio, cmp, nombres, apellidos, correo) VALUES (5, 6, 4, 4, '052876', 'Jorge', 'Salazar Núñez', 'jsalazar@clinicasantaelena.pe');
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (16, 5, 1, '08:00:00', '12:00:00', 30);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (17, 5, 2, '08:00:00', '12:00:00', 30);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (18, 5, 3, '08:00:00', '12:00:00', 30);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (19, 5, 4, '08:00:00', '12:00:00', 30);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (20, 5, 5, '08:00:00', '12:00:00', 30);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (21, 5, 6, '08:00:00', '12:00:00', 30);
INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (7, 'pvega@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'MEDICO');
INSERT INTO medico (id_medico, id_usuario, id_especialidad, id_consultorio, cmp, nombres, apellidos, correo) VALUES (6, 7, 2, 5, '044315', 'Patricia', 'Vega Morales', 'pvega@clinicasantaelena.pe');
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (22, 6, 2, '08:00:00', '12:00:00', 30);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (23, 6, 4, '08:00:00', '12:00:00', 30);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (24, 6, 6, '08:00:00', '12:00:00', 30);
INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (8, 'mparedes@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'MEDICO');
INSERT INTO medico (id_medico, id_usuario, id_especialidad, id_consultorio, cmp, nombres, apellidos, correo) VALUES (7, 8, 6, 6, '049903', 'Miguel', 'Paredes León', 'mparedes@clinicasantaelena.pe');
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (25, 7, 1, '15:00:00', '19:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (26, 7, 3, '15:00:00', '19:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (27, 7, 5, '15:00:00', '19:00:00', 20);
INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (9, 'lflores@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'MEDICO');
INSERT INTO medico (id_medico, id_usuario, id_especialidad, id_consultorio, cmp, nombres, apellidos, correo) VALUES (8, 9, 3, 2, '053410', 'Lucía', 'Flores Gamarra', 'lflores@clinicasantaelena.pe');
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (28, 8, 1, '14:00:00', '18:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (29, 8, 2, '14:00:00', '18:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (30, 8, 3, '14:00:00', '18:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (31, 8, 4, '14:00:00', '18:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (32, 8, 5, '14:00:00', '18:00:00', 20);
INSERT INTO horario (id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_min) VALUES (33, 8, 6, '08:00:00', '13:00:00', 20);

INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (10, 'maria.torres@correo.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'PACIENTE');
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, correo, fecha_nacimiento, consentimiento_datos, fecha_consentimiento) VALUES (1, 10, '72345678', 'María', 'Torres Salas', '987654321', 'maria.torres@correo.pe', '1988-04-12', TRUE, CURRENT_TIMESTAMP);
INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (11, 'jose.perez@correo.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'PACIENTE');
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, correo, fecha_nacimiento, consentimiento_datos, fecha_consentimiento) VALUES (2, 11, '70112233', 'José', 'Pérez Lozano', '986112233', 'jose.perez@correo.pe', '1975-09-30', TRUE, CURRENT_TIMESTAMP);
INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (12, 'carmen.diaz@correo.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'PACIENTE');
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, correo, fecha_nacimiento, consentimiento_datos, fecha_consentimiento) VALUES (3, 12, '45678912', 'Carmen', 'Díaz Villanueva', '985678912', 'carmen.diaz@correo.pe', '1956-02-18', TRUE, CURRENT_TIMESTAMP);

-- Pacientes registrados por recepcion (sin cuenta web)
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (4, NULL, '61732048', 'Pedro', 'Gutiérrez Silva', '930246633', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (5, NULL, '66496156', 'Lucía', 'Chávez Ramos', '997366946', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (6, NULL, '43240447', 'Andrés', 'Vargas Quispe', '919722233', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (7, NULL, '75962432', 'Sofía', 'Rojas Mendoza', '922633920', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (8, NULL, '64540967', 'Martín', 'Castro Flores', '988220482', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (9, NULL, '43892241', 'Valeria', 'Sánchez Vera', '978106871', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (10, NULL, '54408151', 'Diego', 'Ramírez Soto', '915032582', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (11, NULL, '45767821', 'Camila', 'Cruz Medina', '968202938', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (12, NULL, '68063058', 'Raúl', 'Herrera Pinto', '919375836', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (13, NULL, '56150620', 'Elena', 'Campos Aguilar', '922175294', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (14, NULL, '76980155', 'Héctor', 'Ortiz Lara', '966978001', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (15, NULL, '43966838', 'Gabriela', 'Navarro Cueva', '985893910', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (16, NULL, '48308208', 'Óscar', 'Ríos Palomino', '939962626', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (17, NULL, '79124259', 'Natalia', 'Espinoza Tello', '918302983', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (18, NULL, '78728723', 'Iván', 'Cáceres Huerta', '988590039', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (19, NULL, '66620776', 'Rocío', 'Salas Montes', '916655764', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (20, NULL, '54836550', 'Fernando', 'León Barrios', '916252221', TRUE, CURRENT_TIMESTAMP);
INSERT INTO paciente (id_paciente, id_usuario, dni, nombres, apellidos, telefono, consentimiento_datos, fecha_consentimiento) VALUES (21, NULL, '77357148', 'Milagros', 'Fuentes Arce', '927874421', TRUE, CURRENT_TIMESTAMP);

-- Personal de admision (P07)
INSERT INTO usuario (id_usuario, correo, password_hash, rol) VALUES (13, 'recepcion@clinicasantaelena.pe', '$2a$12$RnHrPMJ2sHx2Gy/XLM0.2ey0uwtOYNiVeHU2UqTY7ujGUicScpgje', 'RECEPCIONISTA');

ALTER TABLE usuario ALTER COLUMN id_usuario RESTART WITH 14;
ALTER TABLE paciente ALTER COLUMN id_paciente RESTART WITH 22;
ALTER TABLE horario ALTER COLUMN id_horario RESTART WITH 34;
ALTER TABLE medico ALTER COLUMN id_medico RESTART WITH 9;
ALTER TABLE especialidad ALTER COLUMN id_especialidad RESTART WITH 7;
ALTER TABLE consultorio ALTER COLUMN id_consultorio RESTART WITH 7;
