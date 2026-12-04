#!/usr/bin/env bash
# =============================================================================
# Vigilancia cada 5 minutos (cron). Si /actuator/health no responde UP en 2 intentos,
# reinicia el servicio y deja constancia. Si tras reiniciar sigue caído, registra CRITICO
# (Prometheus/Grafana disparan además la alerta AplicacionCaida).
# =============================================================================
URL=http://127.0.0.1:8081/actuator/health
LOG=/var/log/citas-clinica/mantenimiento.log

ok() { curl -fs --max-time 5 "$URL" | grep -q '"status":"UP"'; }

if ok; then exit 0; fi
sleep 20
if ok; then exit 0; fi

echo "$(date '+%F %T') [health] DOWN: reiniciando citas-clinica" >> "$LOG"
systemctl restart citas-clinica
sleep 60
if ok; then
  echo "$(date '+%F %T') [health] Recuperado tras reinicio" >> "$LOG"
else
  echo "$(date '+%F %T') [health] CRITICO: sigue caído tras reinicio" >> "$LOG"
  exit 1
fi
