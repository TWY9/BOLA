#!/usr/bin/env bash
# =========================================================
#  Apaga la plataforma web BOLA iniciada con ./iniciar.sh
# =========================================================
set -u
cd "$(dirname "$(readlink -f "$0")")" || exit 1

PID_FILE=".bola-servidor.pid"

pids=""
if [ -f "$PID_FILE" ] && kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
  pids="$(cat "$PID_FILE")"
else
  # Respaldo: buscar el servidor aunque falte el archivo .pid
  pids="$(pgrep -f 'bola\.plataforma=si' || true)"
fi

if [ -z "$pids" ]; then
  echo "La plataforma BOLA no está en ejecución."
  rm -f "$PID_FILE"
  exit 0
fi

echo "Apagando la plataforma BOLA..."
for pid in $pids; do
  # Termina el grupo completo (Maven + JVM del servidor)
  kill -TERM -- "-$pid" 2>/dev/null || kill -TERM "$pid" 2>/dev/null
done

for _ in $(seq 1 10); do
  vivos=""
  for pid in $pids; do kill -0 "$pid" 2>/dev/null && vivos="$vivos $pid"; done
  [ -z "$vivos" ] && break
  sleep 1
done

for pid in $pids; do
  if kill -0 "$pid" 2>/dev/null; then
    kill -KILL -- "-$pid" 2>/dev/null || kill -KILL "$pid" 2>/dev/null
  fi
done

rm -f "$PID_FILE"
echo "Plataforma BOLA detenida."
