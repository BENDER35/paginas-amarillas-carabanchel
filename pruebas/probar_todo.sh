#!/usr/bin/env bash
# Ejecuta todas las pruebas de las dos versiones.
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"

echo "############################################################"
echo "#  Páginas Amarillas del Ayuntamiento de Carabanchel        #"
echo "#  Pruebas de funcionamiento                               #"
echo "############################################################"
echo

"$DIR/probar_java.sh"
echo
"$DIR/probar_dotnet.sh"
echo
echo "Todas las pruebas han terminado correctamente."
