#!/usr/bin/env bash
# Compila la versión .NET (multiplataforma; en Windows se ejecuta con iniciar.bat).
set -euo pipefail
cd "$(dirname "$0")"
dotnet build -c Release
