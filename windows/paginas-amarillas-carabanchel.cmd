@echo off
rem Lanzador Windows para paginas-amarillas-carabanchel (delega en el .ps1 de esta carpeta)
setlocal
powershell -ExecutionPolicy Bypass -File "%~dp0paginas-amarillas-carabanchel.ps1" %*
exit /b %ERRORLEVEL%
