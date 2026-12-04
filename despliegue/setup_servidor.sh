#!/usr/bin/env bash
# =============================================================================
# Preparación del servidor (una sola vez) - Ubuntu Server 22.04 / 24.04
# Instala Java 17, MySQL 8 y Nginx; crea el usuario de servicio, carpetas,
# base de datos y firewall. Ejecutar como root:  sudo bash setup_servidor.sh
# =============================================================================
set -euo pipefail

APP=citas-clinica
APP_USER=citas
APP_DIR=/opt/$APP
CONF_DIR=/etc/$APP
LOG_DIR=/var/log/$APP
BACKUP_DIR=/var/backups/$APP

echo "[1/7] Paquetes base"
apt-get update -y
apt-get install -y openjdk-17-jdk-headless maven mysql-server nginx curl ufw gzip certbot python3-certbot-nginx

echo "[2/7] Usuario de servicio sin login (principio de mínimo privilegio)"
id -u "$APP_USER" &>/dev/null || useradd --system --no-create-home --shell /usr/sbin/nologin "$APP_USER"

echo "[3/7] Carpetas"
mkdir -p "$APP_DIR/releases" "$CONF_DIR" "$LOG_DIR" "$BACKUP_DIR"/{diario,semanal}
chown -R "$APP_USER:$APP_USER" "$APP_DIR" "$LOG_DIR"
chmod 750 "$CONF_DIR" "$BACKUP_DIR"

echo "[4/7] Base de datos, catalogos iniciales y usuarios de minimo privilegio"
REPO="$(cd "$(dirname "$0")/.." && pwd)"
read -r -s -p "Contraseña para app_citas: " DB_CLAVE; echo
mysql < "$REPO/docs/script_bd_mysql.sql"
mysql -e "ALTER USER 'app_citas'@'localhost' IDENTIFIED BY '${DB_CLAVE}';
          ALTER USER 'backup_citas'@'localhost' IDENTIFIED BY '${DB_CLAVE}_bk'; FLUSH PRIVILEGES;"

echo "[5/7] Variables de entorno (credenciales fuera del código)"
if [ ! -f "$CONF_DIR/citas.env" ]; then
  cp "$(dirname "$0")/citas.env.example" "$CONF_DIR/citas.env"
  sed -i "s|^DB_PASSWORD=.*|DB_PASSWORD=${DB_CLAVE}|" "$CONF_DIR/citas.env"
fi
chown root:"$APP_USER" "$CONF_DIR/citas.env"; chmod 640 "$CONF_DIR/citas.env"

# Credenciales del usuario de backup para mysqldump (solo root las lee)
cat > /root/.my-backup.cnf <<CNF
[client]
user=backup_citas
password=${DB_CLAVE}_bk
CNF
chmod 600 /root/.my-backup.cnf

echo "[6/7] Servicio systemd y Nginx"
cp "$(dirname "$0")/citas-clinica.service" /etc/systemd/system/
DOMINIO=citas.clinicasantaelena.pe
cp "$(dirname "$0")/nginx-limit.conf" /etc/nginx/conf.d/citas-limit.conf
if [ ! -f "/etc/letsencrypt/live/$DOMINIO/fullchain.pem" ]; then
  # Certificado HTTPS gratuito (el dominio debe apuntar a este servidor)
  certbot certonly --nginx -d "$DOMINIO" --agree-tos -m admin@clinicasantaelena.pe --non-interactive \
    || echo "   AVISO: sin certificado todavia. Ejecute certbot manualmente y vuelva a correr este paso."
fi
if [ -f "/etc/letsencrypt/live/$DOMINIO/fullchain.pem" ]; then
  cp "$(dirname "$0")/nginx-citas.conf" /etc/nginx/sites-available/citas
  ln -sf /etc/nginx/sites-available/citas /etc/nginx/sites-enabled/citas
  rm -f /etc/nginx/sites-enabled/default
  nginx -t && systemctl reload nginx
fi
systemctl daemon-reload
systemctl enable citas-clinica

echo "[7/7] Firewall: solo SSH, HTTP y HTTPS"
ufw default deny incoming
ufw allow OpenSSH
ufw allow 'Nginx Full'
ufw --force enable

echo "Listo. Siguiente paso: sudo ./despliegue/deploy.sh"
