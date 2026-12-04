# Sistema Web de Gestión de Citas Médicas — Clínica Santa Elena

Proyecto del curso **Integrador I: Sistemas – Software** (UTP, 2026).
Autor: Huaraca Huarca Anthony Gean Franco — U21309999.
Versión **1.0.0 — Entrega final**: producto completo, probado, desplegable, monitoreado y con mantenimiento automatizado.

## Tecnologías
| Capa | Herramienta |
|---|---|
| Lenguaje | Java 17 |
| Framework | Spring Boot 3.3 (Web MVC, Security, Validation, JDBC, Mail, Actuator) |
| Vistas | Thymeleaf + CSS propio (guía de estilo del Avance 2) |
| Base de datos | H2 en memoria (perfil `dev`) · MySQL 8 (perfil `prod`) |
| Librerías de apoyo | Google Guava · Apache Commons Lang 3 · Apache POI · OpenPDF · Logback |
| Pruebas | JUnit 5 · Mockito · MockMvc · JaCoCo |
| Seguridad | spring-security-test · SpotBugs + FindSecBugs · OWASP Dependency-Check · OWASP ZAP |
| Monitoreo | Logback JSON · Actuator · Micrometer · Prometheus · Grafana |
| Versiones | Git + GitHub (Git Flow) |

## Cómo ejecutarlo
Requisitos: JDK 17 o superior y Maven 3.9 (o el IDE IntelliJ / NetBeans / VS Code).

```bash
mvn spring-boot:run          # abre http://localhost:8080 (perfil dev, H2 con datos demo)
mvn test                     # pruebas unitarias y de seguridad (surefire)
mvn verify                   # + pruebas de integración y funcionales (failsafe) + cobertura JaCoCo >= 70 %
mvn spotbugs:check           # análisis estático de seguridad (SAST)
mvn verify -Pseguridad       # dependencias vulnerables (OWASP Dependency-Check)
mvn javadoc:javadoc          # documentación en target/site/apidocs
```

Usuarios de demostración (contraseña de todos: `Clinica2026`):

| Rol | Correo |
|---|---|
| Paciente | maria.torres@correo.pe |
| Recepción | recepcion@clinicasantaelena.pe |
| Médico | lramos@clinicasantaelena.pe |
| Administrador | admin@clinicasantaelena.pe |

## Funcionalidades
| RF | Funcionalidad | Pantalla |
|---|---|---|
| RF01 | Registro e inicio de sesión (bloqueo tras 3 intentos) | P01, P02 |
| RF02 | Consulta de especialidades y médicos | P04 |
| RF03 | Disponibilidad en calendario | P04 |
| RF04 | Registro de citas web y en recepción (presencial / teléfono) | P04, P05, P07 |
| RF05 | Reprogramación y cancelación (hasta 24 h antes) | P06 |
| RF06 | Correo de confirmación, cancelación y recordatorio 24 h antes (SMTP) | P12 |
| RF07 | Control de duplicidad (Java + UNIQUE en BD) | — |
| RF08 | Agenda del médico | P08 |
| RF09 | Mantenimiento de médicos y horarios | P09, P10 |
| RF10 | Reportes R01, R02 y R03 en Excel y PDF | P11 |

## Arquitectura (MVC en capas + DAO)
```
pe.clinicasantaelena.citas
├── controller     (C) recibe la petición HTTP y elige la vista
├── service        reglas de negocio (interfaces) · service.impl (implementaciones)
├── dao            patrón DAO: interfaces · dao.jdbc: implementación con JdbcTemplate
├── model          (M) entidades del dominio
├── dto            formularios y filas de reporte
├── security       Spring Security: login, roles, BCrypt, bloqueo por intentos, Actuator protegido
├── report         exportación de reportes: Excel (Apache POI) y PDF (OpenPDF)
├── monitoreo      métricas de negocio, health check propio y requestId en los logs
├── mantenimiento  cron jobs de la aplicación (@Scheduled)
├── exception      excepciones de negocio y manejador global
├── util           enmascarado de datos, política de contraseñas, código de cita
└── config         beans generales y datos de demostración
resources/templates  (V) vistas Thymeleaf
```

## Despliegue, monitoreo y mantenimiento
| Carpeta | Contenido |
|---|---|
| `despliegue/` | `setup_servidor.sh` (Ubuntu + Java 17 + MySQL 8 + Nginx + ufw), `deploy.sh` (Maven + health check + rollback automático), `rollback.sh`, servicio systemd, Nginx con HTTPS |
| `monitoreo/` | Prometheus + Grafana (tablero provisionado) + node-exporter con `docker compose`, reglas de alerta |
| `mantenimiento/` | `backup_bd.sh`, `restaurar_bd.sh`, `verificar_backup.sh`, `health_check.sh`, `limpiar_logs.sh`, `crontab.txt` |
| `seguridad/` | `zap_baseline.sh` (DAST) y exclusiones justificadas de SpotBugs |
| `docs/` | `script_bd_mysql.sql` completo y `PLAN_DESPLIEGUE_MONITOREO_MANTENIMIENTO.md` |

```bash
sudo bash despliegue/setup_servidor.sh     # una vez
sudo ./despliegue/deploy.sh                # cada versión
cd monitoreo && docker compose up -d       # Prometheus + Grafana
sudo crontab mantenimiento/crontab.txt     # backups y tareas de mantenimiento
```

## Flujo de trabajo con Git
- `main`: versión estable. Cada etapa tiene su etiqueta: `v0.3-avance3`, `v0.6-testing`, `v0.7-seguridad`, `v0.8-despliegue`, `v0.9-monitoreo`, `v1.0.0`.
- `develop`: integración.
- `feature/<modulo>`: una rama por funcionalidad, se integra a `develop` con `merge --no-ff`.
- Mensajes de commit en formato `tipo: descripción` (`feat`, `fix`, `test`, `docs`, `chore`).
