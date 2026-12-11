#!/usr/bin/env bash
# Ejecuta la versión .NET desde el código fuente (también sirve en Linux para pruebas).
set -euo pipefail
cd "$(dirname "$0")"
exec dotnet run -c Release -- "$@"
