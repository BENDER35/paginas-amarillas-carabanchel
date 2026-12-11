@echo off
chcp 65001 >nul
setlocal
set "DIR=%~dp0"
dotnet run -c Release --project "%DIR%PaginasAmarillasCarabanchel.csproj" -- %*
endlocal
