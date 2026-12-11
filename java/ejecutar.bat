@echo off
chcp 65001 >nul
setlocal
set "DIR=%~dp0"
if not exist "%DIR%dist\paginas-amarillas-carabanchel.jar" (
  echo No se encontro el JAR. Ejecuta construir.sh en Linux o usa la version .NET.
  echo.
  pause
  exit /b 1
)
java -jar "%DIR%dist\paginas-amarillas-carabanchel.jar" %*
endlocal
