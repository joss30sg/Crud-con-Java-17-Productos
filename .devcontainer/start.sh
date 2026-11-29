#!/usr/bin/env bash
# Arranca product-service dentro del Codespace.
# Los secretos se generan al azar en el Codespace (nunca se versionan) y se reutilizan entre reinicios.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SECRETS="$HOME/.product-service/app.env"
LOG="$HOME/.product-service/app.log"
mkdir -p "$(dirname "$SECRETS")"

if [ ! -f "$SECRETS" ]; then
    umask 077
    {
        echo "APP_JWT_SECRET=$(openssl rand -hex 32)"
        echo "APP_ADMIN_USER=admin"
        echo "APP_ADMIN_PASSWORD=$(openssl rand -hex 12)"
        echo "APP_VIEWER_USER=consulta"
        echo "APP_VIEWER_PASSWORD=$(openssl rand -hex 12)"
    } > "$SECRETS"
fi
set -a; . "$SECRETS"; set +a

if curl -fs http://localhost:8080/actuator/health >/dev/null 2>&1; then
    echo "product-service ya está en marcha."
else
    JAR="$ROOT/backend/target/product-service.jar"
    [ -f "$JAR" ] || (cd "$ROOT/backend" && ./mvnw -B -ntp -q package -DskipTests)
    echo "Arrancando product-service..."
    setsid nohup java -Xms32m -Xmx256m -XX:+UseSerialGC -jar "$JAR" > "$LOG" 2>&1 &
    for _ in $(seq 1 60); do
        curl -fs http://localhost:8080/actuator/health >/dev/null 2>&1 && break
        sleep 2
    done
fi

cat <<EOF

==================================================================================
 product-service en marcha (pestaña PORTS → puerto 8080 → icono del globo)

   Swagger UI : <url del puerto 8080>/swagger-ui.html
   ADMIN      : $APP_ADMIN_USER / $APP_ADMIN_PASSWORD
   USER       : $APP_VIEWER_USER / $APP_VIEWER_PASSWORD

 Logs: tail -f $LOG
 Para compartir la URL con otra persona: PORTS → clic derecho en 8080
 → Port Visibility → Public.
==================================================================================
EOF
