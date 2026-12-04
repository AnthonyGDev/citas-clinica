#!/usr/bin/env bash
# =============================================================================
# Prueba semanal de restauración (domingo 04:00): un backup que no se probó no es un backup.
# Restaura el último archivo en una BD temporal, compara conteos con producción y la borra.
# =============================================================================
set -euo pipefail

DIR=/var/backups/citas-clinica/diario
LOG=/var/log/citas-clinica/mantenimiento.log
TMP_BD=verif_citas_$(date +%Y%m%d)
ULTIMO=$(ls -1t "$DIR"/*.sql.gz | head -n 1)

registrar() { echo "$(date '+%F %T') [verificar] $*" >> "$LOG"; }

sha256sum -c --quiet "$ULTIMO.sha256"
mysql -e "CREATE DATABASE \`$TMP_BD\`"
gunzip -c "$ULTIMO" | mysql "$TMP_BD"

ESTADO=OK
for T in usuario paciente medico especialidad horario cita; do
  N_BK=$(mysql -N -e "SELECT COUNT(*) FROM \`$TMP_BD\`.$T")
  N_PR=$(mysql -N -e "SELECT COUNT(*) FROM bd_citas_clinica.$T")
  # El backup es de las 02:00; producción puede tener algunas filas más, nunca menos
  if [ "$N_BK" -gt "$N_PR" ] || [ "$N_BK" -eq 0 -a "$N_PR" -gt 0 ]; then ESTADO=FALLO; fi
  registrar "$T backup=$N_BK produccion=$N_PR"
done

mysql -e "DROP DATABASE \`$TMP_BD\`"
registrar "Resultado: $ESTADO ($(basename "$ULTIMO"))"
[ "$ESTADO" = "OK" ]
