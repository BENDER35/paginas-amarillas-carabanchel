#!/usr/bin/env bash
# Publica un ejecutable autocontenido para Windows x64 (no requiere .NET instalado).
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"
SALIDA="$DIR/publicar/win-x64"

rm -rf "$SALIDA"
dotnet publish "$DIR/PaginasAmarillasCarabanchel.csproj" \
  -c Release \
  -r win-x64 \
  --self-contained true \
  -p:PublishSingleFile=true \
  -p:IncludeNativeLibrariesForSelfExtract=true \
  -p:EnableCompressionInSingleFile=true \
  -p:DebugType=None \
  -p:DebugSymbols=false \
  -o "$SALIDA"

echo "Publicado en: $SALIDA"
ls -lh "$SALIDA"
