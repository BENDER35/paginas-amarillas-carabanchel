#!/usr/bin/env bash
# Pruebas automáticas de la versión .NET.
set -euo pipefail
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
cd "$RAIZ"

TOTAL=0
FALLOS=0

comprobar() {
  local nombre="$1"
  shift
  TOTAL=$((TOTAL + 1))
  if "$@" >/tmp/opencode/prueba_dotnet.log 2>&1; then
    echo "  OK  $nombre"
  else
    echo "  FALLO  $nombre"
    sed 's/^/      /' /tmp/opencode/prueba_dotnet.log
    FALLOS=$((FALLOS + 1))
  fi
}

contiene() {
  local texto="$1" esperado="$2"
  [[ "$texto" == *"$esperado"* ]]
}

echo "== Validación de datos =="
python3 pruebas/validar_datos.py

echo "== Compilación .NET =="
dotnet build "$RAIZ/dotnet/PaginasAmarillasCarabanchel.csproj" -c Release -v quiet

EJECUTAR=(dotnet run --project "$RAIZ/dotnet/PaginasAmarillasCarabanchel.csproj" -c Release --no-build --)

echo "== Pruebas de la versión .NET =="

SALIDA=$("${EJECUTAR[@]}" version)
comprobar "version muestra 1.0.0" contiene "$SALIDA" "1.0.0"

SALIDA=$("${EJECUTAR[@]}" buscar "Carlos Izquierdo")
comprobar "busca persona Carlos Izquierdo" contiene "$SALIDA" "persona-carlos-izquierdo"
comprobar "busca sede con persona de referencia" contiene "$SALIDA" "jmd-carabanchel"

SALIDA=$("${EJECUTAR[@]}" buscar "915 133 085")
comprobar "busca por teléfono" contiene "$SALIDA" "agencia-empleo-carabanchel"

SALIDA=$("${EJECUTAR[@]}" buscar "servicios sociales")
NUM=$(printf '%s\n' "$SALIDA" | grep -c 'css-' || true)
comprobar "encuentra los 3 centros de servicios sociales" test "$NUM" -eq 3

SALIDA=$("${EJECUTAR[@]}" buscar "maria teresa")
comprobar "búsqueda sin acentos" contiene "$SALIDA" "persona-maria-teresa-regalado"

SALIDA=$("${EJECUTAR[@]}" buscar "OMIC")
comprobar "busca OMIC" contiene "$SALIDA" "omic-carabanchel"

SALIDA=$("${EJECUTAR[@]}" listar --tipo=persona)
NUM=$(printf '%s\n' "$SALIDA" | grep -c ' persona ' || true)
comprobar "filtro por tipo persona" test "$NUM" -eq 3

SALIDA=$("${EJECUTAR[@]}" ver jmd-carabanchel)
comprobar "ficha muestra email" contiene "$SALIDA" "jmcarabanchel@madrid.es"
comprobar "ficha muestra dirección" contiene "$SALIDA" "Plaza de Carabanchel, 1"

SALIDA=$("${EJECUTAR[@]}" buscar "zzzz-no-existe")
comprobar "mensaje sin resultados" contiene "$SALIDA" "No se han encontrado fichas"

SALIDA=$("${EJECUTAR[@]}" --help)
comprobar "ayuda muestra comandos" contiene "$SALIDA" "buscar <texto>"

SALIDA=$(printf '1\nCarlos\n0\n' | "${EJECUTAR[@]}")
comprobar "modo interactivo" contiene "$SALIDA" "Carlos Izquierdo"

"${EJECUTAR[@]}" buscar "cultura" --json >/tmp/opencode/dotnet_prueba.json
comprobar "JSON válido y con 6 resultados" python3 -c "
import json
d = json.load(open('/tmp/opencode/dotnet_prueba.json'))
assert len(d) == 6, len(d)
assert d[0]['distrito'] == 'Carabanchel'
assert 'nombre' in d[0]
"

SALIDA=$("${EJECUTAR[@]}" --datos="$RAIZ/datos/directorio_carabanchel.csv" buscar "Zaida")
comprobar "carga CSV externo con --datos" contiene "$SALIDA" "css-zaida"

echo
if [ "$FALLOS" -eq 0 ]; then
  echo ".NET: $TOTAL pruebas superadas."
  exit 0
fi
echo ".NET: $FALLOS de $TOTAL pruebas fallidas."
exit 1
