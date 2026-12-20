@echo off
setlocal
rem Version 0.5.0 (tutor y voz opcionales: requieren la carpeta _ia junto al proyecto).
set "EUSKERA_EXE=%~dp0prototipo_b07n\entrega\Personal-0.5.0\Windows\Euskera\Euskera.exe"
rem Para volver a 0.4.0, usa esta linea en lugar de la anterior:
rem set "EUSKERA_EXE=%~dp0prototipo_b07n\entrega\Personal-0.4.0\Windows\Euskera\Euskera.exe"
if not exist "%EUSKERA_EXE%" (
  echo No se encuentra la aplicacion personal compilada.
  echo Consulta README.md para localizar la entrega y los resultados de validacion.
  pause
  exit /b 1
)
start "" "%EUSKERA_EXE%"
