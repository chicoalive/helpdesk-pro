#!/bin/sh
set -eu
# No administrative CLI, shell interpolation of secrets, heap dump or access logs.
if [ "$#" -ne 0 ] || [ "${APP_SEED_DEMO_ENABLED:-}" != false ] || [ "${APP_PUBLIC_DEMO_ENABLED:-}" != true ] || [ "${SPRING_PROFILES_ACTIVE:-}" != prod,public-demo ]; then
  echo 'Inicialização recusada: use somente o perfil dedicado de demonstração.' >&2
  exit 64
fi
case "${PORT:-}" in ''|*[!0-9]*) echo 'Porta inválida.' >&2; exit 64 ;; esac
if [ "$PORT" -lt 1024 ] || [ "$PORT" -gt 65535 ]; then exit 64; fi
envsubst '${PORT}' < /app/nginx.conf.template > /tmp/nginx.conf
java -Xms64m -Xmx256m -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=48m -XX:MaxDirectMemorySize=32m -XX:+UseSerialGC -XX:ActiveProcessorCount=1 -Xss512k -XX:+ExitOnOutOfMemoryError -Djava.awt.headless=true -jar /app/app.jar &
java_pid=$!
nginx_pid=''
stop() { trap - INT TERM EXIT; kill -TERM "$java_pid" ${nginx_pid:+"$nginx_pid"} 2>/dev/null || true; wait "$java_pid" 2>/dev/null || true; }
trap stop INT TERM EXIT
# The edge must not advertise readiness before Spring/database bootstrap succeeds.
nginx -c /tmp/nginx.conf -g 'daemon off;' &
nginx_pid=$!
while kill -0 "$java_pid" 2>/dev/null && kill -0 "$nginx_pid" 2>/dev/null; do sleep 1; done
exit 1
