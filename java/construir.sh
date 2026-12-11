#!/usr/bin/env bash
# Compila la versión Java y genera dist/paginas-amarillas-carabanchel.jar
set -euo pipefail
cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
  echo "Error: no se encontró javac. Instala un JDK 17 o superior." >&2
  exit 1
fi

rm -rf build
mkdir -p build/classes dist
find src -name '*.java' | sort > build/fuentes.txt
javac --release 17 -encoding UTF-8 -d build/classes @build/fuentes.txt
mkdir -p build/classes/datos
cp ../datos/directorio_carabanchel.csv build/classes/datos/
jar --create --file dist/paginas-amarillas-carabanchel.jar \
  --main-class es.madrid.carabanchel.paginasamarillas.Main \
  -C build/classes .

echo "Compilado: $(pwd)/dist/paginas-amarillas-carabanchel.jar"
