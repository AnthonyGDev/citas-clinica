#!/usr/bin/env bash
# =============================================================================
# Backup de la base de datos bd_citas_clinica (lo ejecuta cron a las 02:00).
#  - mysqldump consistente sin bloquear la operación (--single-transaction)
#  - comprimido con gzip + suma SHA-256 para verificar integridad
#  - retención: 7 diarios y 4 semanales (copia del domingo)
#  - copia fuera del servidor (opcional) con rclone a Google Drive/OneDrive
# =============================================================================
set -euo pipefail

BD=bd_citas_clinica
DIR=/var/backups/citas-clinica
LOG=/var/log/citas-clinica/mantenimiento.log
FECHA=$(date +%Y%m%d_%H%M)
ARCHIVO="$DIR/diario/${BD}_${FECHA}.sql.gz"

registrar() { echo "$(date '+%F %T') [backup] $*" >> "$LOG"; }

trap 'registrar "ERROR en la línea $LINENO"; exit 1' ERR

registrar "Inicio"
mysqldump --defaults-extra-file=/root/.my-backup.cnf \
          --single-transaction --routines --triggers --no-tablespaces \
          "$BD" | gzip -9 > "$ARCHIVO"

# Validaciones mínimas: archivo no vacío y gzip íntegro
[ -s "$ARCHIVO" ] || { registrar "ERROR: backup vacío"; exit 1; }
gzip -t "$ARCHIVO"
sha256sum "$ARCHIVO" > "$ARCHIVO.sha256"
chmod 600 "$ARCHIVO" "$ARCHIVO.sha256"

# Copia semanal (domingo)
if [ "$(date +%u)" -eq 7 ]; then
  cp "$ARCHIVO" "$ARCHIVO.sha256" "$DIR/semanal/"
fi

# Retención
find "$DIR/diario"  -name "*.sql.gz*" -mtime +7  -delete
find "$DIR/semanal" -name "*.sql.gz*" -mtime +28 -delete

# Copia externa (regla 3-2-1). Requiere configurar: rclone config  -> remoto "nube"
if command -v rclone >/dev/null && rclone listremotes | grep -q '^nube:'; then
  rclone copy "$ARCHIVO" nube:backups-citas/ && registrar "Copia externa OK"
fi

registrar "OK $(basename "$ARCHIVO") ($(du -h "$ARCHIVO" | cut -f1))"
