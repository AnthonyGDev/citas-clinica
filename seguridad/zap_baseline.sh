#!/usr/bin/env bash
# Prueba dinámica de seguridad (DAST) con OWASP ZAP en modo baseline (pasivo, no destructivo).
# Ejecutar contra el entorno de pruebas, nunca contra producción con datos reales.
#   ./zap_baseline.sh https://citas-staging.clinicasantaelena.pe
OBJETIVO=${1:-http://host.docker.internal:8080}
mkdir -p reportes
docker run --rm -v "$(pwd)/reportes:/zap/wrk:rw" -t ghcr.io/zaproxy/zaproxy:stable \
  zap-baseline.py -t "$OBJETIVO" -r zap_reporte.html -J zap_reporte.json -I
echo "Reporte: seguridad/reportes/zap_reporte.html"
