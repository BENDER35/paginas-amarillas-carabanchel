@echo off
chcp 65001 >nul
setlocal
set "DIR=%~dp0"

if exist "%DIR%dotnet\publicar\win-x64\PaginasAmarillasCarabanchel.exe" (
  "%DIR%dotnet\publicar\win-x64\PaginasAmarillasCarabanchel.exe" %*
  goto :fin
)
if exist "%DIR%dotnet\bin\Release\net8.0\PaginasAmarillasCarabanchel.exe" (
  "%DIR%dotnet\bin\Release\net8.0\PaginasAmarillasCarabanchel.exe" %*
  goto :fin
)
if exist "%DIR%dotnet\bin\Release\net8.0\PaginasAmarillasCarabanchel.dll" (
  dotnet "%DIR%dotnet\bin\Release\net8.0\PaginasAmarillasCarabanchel.dll" %*
  goto :fin
)

echo No se encontro la version .NET compilada.
echo Instala el SDK de .NET 8 o superior y ejecuta: dotnet build -c Release
echo.
pause
exit /b 1

:fin
endlocal
