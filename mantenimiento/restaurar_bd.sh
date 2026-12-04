#!/usr/bin/env bash
# =============================================================================
# Restaura un backup.  Uso:
#   sudo ./restaurar_bd.sh /var/backups/citas-clinica/diario/bd_citas_clinica_20261204_0200.sql.gz [bd_destino]
# Por defecto restaura en bd_citas_clinica (PRODUCCIÓN): detiene la app y pide confirmación.
# =============================================================================
set -euo pipefail

ARCHIVO=${1:?Indique el archivo .sql.gz}
DESTINO=${2:-bd_citas_clinica}
LOG=/var/log/citas-clinica/mantenimiento.log

sha256sum -c "$ARCHIVO.sha256" || { echo "Checksum inválido, se cancela"; exit 1; }

if [ "$DESTINO" = "bd_citas_clinica" ]; then
  read -r -p "Se reemplazarán los datos de PRODUCCIÓN. Escriba RESTAURAR para continuar: " OK
  [ "$OK" = "RESTAURAR" ] || exit 1
  # Respaldo de seguridad del estado actual antes de sobrescribir
  /opt/citas-clinica/mantenimiento/backup_bd.sh
  systemctl stop citas-clinica
fi

mysql -e "CREATE DATABASE IF NOT EXISTS \`$DESTINO\` CHARACTER SET utf8mb4"
gunzip -c "$ARCHIVO" | mysql "$DESTINO"

[ "$DESTINO" = "bd_citas_clinica" ] && systemctl start citas-clinica
echo "$(date '+%F %T') [restaurar] $(basename "$ARCHIVO") -> $DESTINO" | tee -a "$LOG"
