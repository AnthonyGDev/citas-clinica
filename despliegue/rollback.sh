#!/usr/bin/env bash
# Vuelve manualmente a la versión anterior del JAR.  Uso: sudo ./rollback.sh
set -euo pipefail
APP_DIR=/opt/citas-clinica
ACTUAL=$(readlink -f "$APP_DIR/current.jar")
ANTERIOR=$(ls -1t "$APP_DIR"/releases/*.jar | grep -v "$ACTUAL" | head -n 1)
[ -n "$ANTERIOR" ] || { echo "No hay versión anterior"; exit 1; }
ln -sfn "$ANTERIOR" "$APP_DIR/current.jar"
systemctl restart citas-clinica
echo "$(date '+%F %T') Rollback manual: $ACTUAL -> $ANTERIOR" | tee -a /var/log/citas-clinica/despliegues.log
