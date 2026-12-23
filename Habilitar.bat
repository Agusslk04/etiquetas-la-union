@echo off
cd /d "%~dp0"
rem Habilita el sistema en ESTA compu con un permiso generado por el proveedor.
rem Antes de ejecutarlo, copia el archivo "licencia.firma" (del pendrive) a esta
rem misma carpeta (al lado de este archivo).

rem Necesita permisos de administrador para que arranque con Windows.
net session >nul 2>&1
if errorlevel 1 (
	echo Pidiendo permiso de administrador...
	powershell -NoProfile -Command "Start-Process -FilePath '%~f0' -Verb RunAs"
	exit /b
)

title Etiquetas La Union - HABILITAR
if not exist "%~dp0licencia.firma" if not exist "%~dp0sistema\licencia.firma" (
	echo.
	echo   Falta el permiso de uso.
	echo   Copia el archivo "licencia.firma" del pendrive a esta carpeta:
	echo   %~dp0
	echo   y volve a ejecutar "Habilitar.bat".
	echo.
	pause
	exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\sistema.ps1" -Accion Habilitar
if not errorlevel 1 start "" http://localhost:8081
pause
