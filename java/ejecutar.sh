#!/usr/bin/env bash
# Ejecuta la versión Java; compila automáticamente si el JAR no existe.
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"
JAR="$DIR/dist/paginas-amarillas-carabanchel.jar"

if [ ! -f "$JAR" ]; then
  "$DIR/construir.sh"
fi

exec java -jar "$JAR" "$@"
