#!/usr/bin/env bash
set -euo pipefail
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
"$RAIZ/scripts/compilar.sh"
cd "$RAIZ"
mkdir -p build/tests
CP="build/comunes:build/cliente:build/servidor"
javac -encoding UTF-8 --release 24 -cp "$CP" -d build/tests tests/ConfigurarPartidaTest.java
java -Djava.awt.headless=true -cp "$CP:build/tests" ConfigurarPartidaTest
