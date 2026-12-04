#!/usr/bin/env bash
# Limpieza semanal: Logback ya rota y borra sus archivos; este script cubre lo demás
# (access log de Tomcat, heap dumps, logs de Nginx antiguos) y avisa si el disco está alto.
set -euo pipefail
LOG_DIR=/var/log/citas-clinica
LOG=$LOG_DIR/mantenimiento.log

find "$LOG_DIR" -name "access*.log" -mtime +30 -delete
find "$LOG_DIR" -name "*.hprof"     -mtime +7  -delete
find /var/log/nginx -name "citas_*.gz" -mtime +60 -delete
journalctl --vacuum-time=30d >/dev/null 2>&1 || true

USO=$(df --output=pcent / | tail -1 | tr -dc '0-9')
echo "$(date '+%F %T') [limpieza] OK. Uso de disco: ${USO}%" >> "$LOG"
[ "$USO" -lt 85 ] || echo "$(date '+%F %T') [limpieza] AVISO: disco al ${USO}%" >> "$LOG"
