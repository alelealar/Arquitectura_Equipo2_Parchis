#!/usr/bin/env bash
set -euo pipefail
RAIZ="$(cd "$(dirname "$0")" && pwd)"
cd "$RAIZ"
./scripts/compilar.sh
REGISTRO="$RAIZ/build/servidor.log"
./scripts/servidor.sh > "$REGISTRO" 2>&1 &
PARCHIS_PID=$!
limpiar() {
    kill "$PARCHIS_PID" 2>/dev/null || true
    wait "$PARCHIS_PID" 2>/dev/null || true
}
trap limpiar EXIT
trap 'exit 130' INT TERM
LISTO=false
for ((i=0; i<50; i++)); do
    if ! kill -0 "$PARCHIS_PID" 2>/dev/null; then break; fi
    LINEA=""
    if [[ -s "$REGISTRO" ]]; then IFS= read -r LINEA < "$REGISTRO" || true; fi
    if [[ "$LINEA" == 'Servidor Parchís escuchando'* ]]; then LISTO=true; break; fi
    sleep 0.1
done
if [[ "$LISTO" != true ]]; then
    cat "$REGISTRO"
    printf '%s\n' 'No se pudo iniciar el servidor. Si ya tienes uno abierto, usa ./scripts/cliente.sh.'
    read -r -p 'Pulsa Enter para cerrar.' || true
    exit 1
fi
printf '%s\n' 'Abriendo Parchís. Al cerrar el cliente se detendrá este servidor.'
./scripts/cliente.sh
