#!/usr/bin/env bash
set -euo pipefail
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
if [[ ! -f "$RAIZ/build/Parchis-Servidor.jar" ]]; then "$RAIZ/scripts/compilar.sh"; fi
exec java -cp "$RAIZ/build/Parchis-Comunes.jar:$RAIZ/build/Parchis-Servidor.jar" com.parchis.servidor.ParchisServidor "$@"
