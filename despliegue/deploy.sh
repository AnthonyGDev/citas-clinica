#!/usr/bin/env bash
# =============================================================================
# Despliegue de una nueva versión con Maven.
#   1. Compila, ejecuta pruebas y verifica cobertura (mvn clean verify)
#   2. Copia el JAR versionado a /opt/citas-clinica/releases/
#   3. Cambia el enlace current.jar y reinicia el servicio
#   4. Verifica /actuator/health; si falla, vuelve a la versión anterior (rollback)
# Uso (en el servidor, dentro del repositorio):  sudo ./despliegue/deploy.sh
# =============================================================================
set -euo pipefail

APP=citas-clinica
APP_DIR=/opt/$APP
HEALTH_URL=http://127.0.0.1:8081/actuator/health
LOG=/var/log/$APP/despliegues.log

registrar() { echo "$(date '+%F %T') $*" | tee -a "$LOG"; }

registrar "== Inicio de despliegue (commit $(git rev-parse --short HEAD)) =="

# 1. Build con pruebas: si una prueba o la cobertura falla, no se despliega
mvn -B clean verify
VERSION=$(mvn -q help:evaluate -Dexpression=project.version -DforceStdout)
JAR="target/$APP-$VERSION.jar"
[ -f "$JAR" ] || { registrar "ERROR: no se generó $JAR"; exit 1; }

# 2. Copia versionada (se conservan las versiones anteriores)
DESTINO="$APP_DIR/releases/$APP-$VERSION-$(date +%Y%m%d%H%M).jar"
cp "$JAR" "$DESTINO"
chown citas:citas "$DESTINO"
ANTERIOR=$(readlink -f "$APP_DIR/current.jar" 2>/dev/null || true)

# 3. Activar la nueva versión
ln -sfn "$DESTINO" "$APP_DIR/current.jar"
systemctl restart $APP
registrar "Versión $VERSION activada, esperando health check..."

# 4. Health check: hasta 90 s
for i in $(seq 1 18); do
  sleep 5
  if curl -fs "$HEALTH_URL" | grep -q '"status":"UP"'; then
    registrar "OK: $APP $VERSION desplegado y saludable"
    # Se conservan solo las 5 últimas versiones
    ls -1t "$APP_DIR"/releases/*.jar | tail -n +6 | xargs -r rm -f
    exit 0
  fi
done

# Rollback automático
registrar "FALLO: health check no respondió UP. Rollback a $ANTERIOR"
if [ -n "$ANTERIOR" ]; then
  ln -sfn "$ANTERIOR" "$APP_DIR/current.jar"
  systemctl restart $APP
fi
exit 1
