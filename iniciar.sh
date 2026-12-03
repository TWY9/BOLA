#!/usr/bin/env bash
# =========================================================
#  Inicia la plataforma web BOLA (servidor Java + API REST)
#  en segundo plano y abre el navegador.
#
#  Uso:   ./iniciar.sh          (puerto 8080)
#         ./iniciar.sh 9090     (otro puerto)
#  Para apagarlo:  ./detener.sh
# =========================================================
set -u

# Trabajar siempre desde la carpeta del proyecto, sin importar desde dónde se llame
cd "$(dirname "$(readlink -f "$0")")" || exit 1

PUERTO="${1:-8080}"
PID_FILE=".bola-servidor.pid"
LOG_FILE="bola-servidor.log"
URL="http://localhost:$PUERTO"
ESPERA_MAX=120   # segundos (la primera vez Maven puede tardar en descargar dependencias)

puerto_ocupado() {
  (exec 3<>"/dev/tcp/127.0.0.1/$PUERTO") 2>/dev/null
}

abrir_navegador() {
  if command -v xdg-open >/dev/null 2>&1; then
    xdg-open "$URL" >/dev/null 2>&1 &
  else
    echo "Abre manualmente en tu navegador: $URL"
  fi
}

# ¿Ya está corriendo?
if [ -f "$PID_FILE" ] && kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
  echo "BOLA ya está en ejecución (PID $(cat "$PID_FILE")) en $URL"
  abrir_navegador
  exit 0
fi
rm -f "$PID_FILE"

if puerto_ocupado; then
  echo "[ERROR] El puerto $PUERTO ya está ocupado por otro programa."
  echo "        Prueba con otro puerto, por ejemplo:  ./iniciar.sh 9090"
  exit 1
fi

for programa in java mvn; do
  if ! command -v "$programa" >/dev/null 2>&1; then
    echo "[ERROR] No se encontró '$programa'. Instala Java 17+ y Apache Maven."
    exit 1
  fi
done

echo "Compilando e iniciando la plataforma BOLA en $URL ..."
# setsid crea un grupo de procesos propio para poder apagar todo (Maven + Java) con detener.sh
setsid mvn -q compile exec:java -Dbola.plataforma=si -Dexec.args="$PUERTO" > "$LOG_FILE" 2>&1 < /dev/null &
echo $! > "$PID_FILE"

segundos=0
until puerto_ocupado; do
  if ! kill -0 "$(cat "$PID_FILE")" 2>/dev/null; then
    echo "[ERROR] El servidor se detuvo al iniciar. Últimas líneas de $LOG_FILE:"
    tail -n 20 "$LOG_FILE"
    rm -f "$PID_FILE"
    exit 1
  fi
  if [ "$segundos" -ge "$ESPERA_MAX" ]; then
    echo "[ERROR] El servidor no respondió en $ESPERA_MAX s. Revisa $LOG_FILE"
    exit 1
  fi
  sleep 1
  segundos=$((segundos + 1))
done

echo "Plataforma BOLA lista en $URL  (PID $(cat "$PID_FILE"), registro en $LOG_FILE)"
echo "Para apagarla ejecuta:  ./detener.sh"
abrir_navegador
