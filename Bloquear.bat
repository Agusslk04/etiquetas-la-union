@echo off
cd /d "%~dp0"
rem Bloquea el sistema en ESTA compu: lo apaga, lo saca del inicio de Windows
rem y lo deja imposible de usar hasta que se habilite con un permiso del proveedor.
rem Los datos (productos, cargas) NO se borran.

rem Necesita permisos de administrador para sacar la tarea de Windows.
net session >nul 2>&1
if errorlevel 1 (
	echo Pidiendo permiso de administrador...
	powershell -NoProfile -Command "Start-Process -FilePath '%~f0' -Verb RunAs"
	exit /b
)

title Etiquetas La Union - BLOQUEAR
echo.
echo  ====================================================
echo   BLOQUEAR el sistema de etiquetas de esta compu
echo  ====================================================
echo.
echo   - Deja de arrancar con Windows.
echo   - No se va a poder usar ni abrir a mano.
echo   - Los productos y las cargas NO se borran.
echo   - Para volver a prenderlo hace falta un permiso tuyo.
echo.
set "RESP="
set /p "RESP=Escribi  BLOQUEAR  y Enter para confirmar (o cerra la ventana): "
if /i not "%RESP%"=="BLOQUEAR" (
	echo.
	echo Cancelado. No se toco nada.
	pause
	exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\sistema.ps1" -Accion Bloquear
pause
