@echo off
cd /d "%~dp0"
rem BORRA TODO el sistema de etiquetas de ESTA compu:
rem   - lo saca del inicio de Windows y lo apaga
rem   - borra la base de datos
rem   - borra la carpeta del sistema
rem Antes hace una copia de respaldo en el Escritorio (por las dudas).
rem PostgreSQL, Java y Git NO se tocan.

rem Necesita permisos de administrador.
net session >nul 2>&1
if errorlevel 1 (
	echo Pidiendo permiso de administrador...
	powershell -NoProfile -Command "Start-Process -FilePath '%~f0' -Verb RunAs"
	exit /b
)

title Etiquetas La Union - BORRAR TODO
echo.
echo  ========================================================
echo   BORRAR TODO el sistema de etiquetas de esta compu
echo  ========================================================
echo.
echo   Se va a:
echo    - sacar del inicio de Windows y apagar
echo    - borrar la BASE DE DATOS (productos, cargas)
echo    - borrar la carpeta del sistema
echo   Primero se hace una copia de respaldo en el Escritorio.
echo   Esto NO se puede deshacer.
echo.
set "RESP="
set /p "RESP=Escribi  BORRAR  y Enter para confirmar (o cerra la ventana): "
if /i not "%RESP%"=="BORRAR" (
	echo.
	echo Cancelado. No se toco nada.
	pause
	exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\borrar.ps1"
echo.
pause
