#!/usr/bin/env bash
# Verifica que las ramas main de GitHub y GitLab apuntan al mismo commit.
# Uso: ./herramientas/verificar_espejo.sh [--esperar]
set -euo pipefail

GH_URL="https://github.com/BENDER35/paginas-amarillas-carabanchel.git"
GL_URL="https://gitlab.com/BENDER_5000/paginas-amarillas-carabanchel.git"
ESPERAR="${1:-}"

leer_sha() {
  local sha_main=$(git ls-remote "$1" refs/heads/main 2>/dev/null | awk '{print $1}' | head -1)
  local sha_master=$(git ls-remote "$1" refs/heads/master 2>/dev/null | awk '{print $1}' | head -1)
  if [ -n "$sha_main" ]; then echo "$sha_main"; elif [ -n "$sha_master" ]; then echo "$sha_master"; else echo ""; fi
}

if [ "$ESPERAR" = "--esperar" ]; then
  for intento in $(seq 1 24); do
    GH_SHA="$(leer_sha "$GH_URL")"
    GL_SHA="$(leer_sha "$GL_URL")"
    if [ -n "$GH_SHA" ] && [ "$GH_SHA" = "$GL_SHA" ]; then
      echo "Espejo sincronizado: $GH_SHA"
      exit 0
    fi
    echo "Intento $intento/24: GitHub=${GH_SHA:-?} GitLab=${GL_SHA:-?}"
    sleep 5
  done
  echo "El espejo no se ha sincronizado a tiempo." >&2
  exit 1
fi

GH_SHA="$(leer_sha "$GH_URL")"
GL_SHA="$(leer_sha "$GL_URL")"

echo "GitHub main: $GH_SHA"
echo "GitLab main: $GL_SHA"

if [ -n "$GH_SHA" ] && [ "$GH_SHA" = "$GL_SHA" ]; then
  echo "OK: las dos ramas principales están sincronizadas."
  exit 0
fi

echo "AVISO: las ramas no coinciden. Los flujos de espejo pueden tardar unos segundos." >&2
exit 1
