#!/usr/bin/env bash
set -euo pipefail
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
cd "$RAIZ"
mkdir -p build/comunes build/servidor build/cliente
find Parchis-Comunes/src/main/java -name '*.java' > build/comunes.sources
find Parchis-Servidor/src/main/java -name '*.java' > build/servidor.sources
find Parchis-Cliente/src/main/java -name '*.java' > build/cliente.sources
javac -encoding UTF-8 --release 24 -d build/comunes @build/comunes.sources
javac -encoding UTF-8 --release 24 -cp build/comunes -d build/servidor @build/servidor.sources
javac -encoding UTF-8 --release 24 -cp build/comunes -d build/cliente @build/cliente.sources
jar --create --file build/Parchis-Comunes.jar -C build/comunes .
jar --create --file build/Parchis-Servidor.jar --main-class com.parchis.servidor.ParchisServidor -C build/servidor .
jar --create --file build/Parchis-Cliente.jar --main-class com.parchis.cliente.ParchisCliente -C build/cliente .
printf '%s\n' 'Compilación terminada. Archivos en build/.'
