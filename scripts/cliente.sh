#!/usr/bin/env bash
set -euo pipefail
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
if [[ ! -f "$RAIZ/build/Parchis-Cliente.jar" ]]; then "$RAIZ/scripts/compilar.sh"; fi
exec java -cp "$RAIZ/build/Parchis-Comunes.jar:$RAIZ/build/Parchis-Cliente.jar" com.parchis.cliente.ParchisCliente "$@"
