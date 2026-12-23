@echo off
cd /d "%~dp0"
rem SOLO en la compu del proveedor (la que tiene la clave privada).
rem Genera el archivo "licencia.firma" para habilitar el sistema en la compu del cliente.
rem
rem   Generar permiso.bat          pregunta cuantos dias
rem   Generar permiso.bat 30       permiso por 30 dias
rem   Generar permiso.bat siempre  permiso sin vencimiento
title Etiquetas La Union - Generar permiso
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\permiso.ps1" %*
echo.
pause
