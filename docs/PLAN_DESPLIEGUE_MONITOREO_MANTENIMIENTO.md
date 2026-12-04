# Plan de despliegue, monitoreo y mantenimiento — citas-clinica 1.0.0

## 1. Despliegue
| Paso | Comando | Resultado esperado |
|---|---|---|
| Preparar servidor (una vez) | `sudo bash despliegue/setup_servidor.sh` | Java 17, Maven, MySQL 8 con `bd_citas_clinica`, Nginx con HTTPS, ufw 22/80/443 |
| Construir y desplegar | `sudo ./despliegue/deploy.sh` | `mvn clean verify` OK → JAR en `/opt/citas-clinica/releases` → servicio reiniciado → `/actuator/health` UP |
| Volver atrás | `sudo ./despliegue/rollback.sh` | `current.jar` apunta a la versión anterior |

Credenciales en `/etc/citas-clinica/citas.env` (640, fuera de Git). La aplicación escucha en 127.0.0.1:8080 y Actuator en 127.0.0.1:8081; solo Nginx publica el 443.

## 2. Monitoreo
| Qué | Herramienta | Frecuencia | Responsable | Acción |
|---|---|---|---|---|
| Disponibilidad | `health_check.sh` + Prometheus | 5 min / 15 s | Automático | Reinicio; si persiste, alerta crítica |
| Latencia p95 (< 2 s) y errores 5xx (< 1 %) | Grafana | Continuo; revisión 08:00 | Administrador de TI | Buscar por `requestId` en `app.json` |
| Errores | `errores.json` | Diaria | Desarrollador | Corregir (mantenimiento correctivo) |
| Seguridad | `seguridad.json`, `login_fallidos_total` | Diaria / al alertar | Administrador de TI | Bloquear IP en ufw/Nginx |
| Recursos (heap, pool, disco) | Grafana + node-exporter | Semanal | Administrador de TI | Ampliar recursos o ajustar retención |
| Negocio (citas por especialidad, conflictos) | Grafana + reporte R01/R02 | Mensual | Jefatura de admisión | Ajustar horarios |

Procedimiento ante alerta: confirmar en Grafana → revisar `/actuator/health` y `errores.json` → aplicar la acción → si no se recupera en 15 min, `rollback.sh` → registrar el incidente.

## 3. Mantenimiento
**Cron jobs de la aplicación** (`TareasProgramadas`): recordatorios cada hora, no asistidas a las 23:00, desbloqueo de cuentas cada 5 min.

**Crontab del servidor** (`mantenimiento/crontab.txt`): backup 02:00 diario, prueba de restauración domingo 04:00, health check cada 5 min, limpieza de logs domingo 03:30, renovación HTTPS 2 veces al día, optimización de tablas mensual.

**Backups:** regla 3-2-1 · mysqldump `--single-transaction` + gzip + SHA-256 · 7 diarios + 4 semanales · copia externa con rclone · RPO 24 h · RTO 1 h.

| Frecuencia | Actividad |
|---|---|
| Diaria | Revisar `mantenimiento.log` (backup OK) y `errores.json` |
| Semanal | Prueba de restauración automática, limpieza de logs, `mvn verify -Pseguridad` |
| Mensual | `apt upgrade` en ventana de mantenimiento, `mysqlcheck --optimize`, revisión de métricas |
| Trimestral | Actualizar dependencias de Spring/Java, simulacro de recuperación completa |

**Restaurar:** `sudo ./mantenimiento/restaurar_bd.sh <archivo.sql.gz>` (valida checksum, respalda el estado actual, detiene la app, restaura, la levanta).
