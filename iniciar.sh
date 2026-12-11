#!/usr/bin/env bash
# Lanzador para Linux: usa la versión Java.
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"
exec "$DIR/java/ejecutar.sh" "$@"
