@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0\.."

echo ========================================================================
echo   Sistema de Gestion de Biblioteca Escolar
echo   Autor: CORTEZ PENA JHAIR ANDERSON - Programacion II (UCB, Gestion 2026)
echo ========================================================================
echo.

set "JAVA_BIN=java"
if exist "C:\Program Files\Java\jdk-21.0.12.1\bin\java.exe" (
    set "JAVA_BIN=C:\Program Files\Java\jdk-21.0.12.1\bin\java.exe"
) else if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_BIN=%JAVA_HOME%\bin\java.exe"
)

if not exist "ejecutable\BibliotecaEscolar.jar" (
    echo [ERROR] No se encontro ejecutable\BibliotecaEscolar.jar
    pause
    exit /b 1
)

echo Iniciando aplicacion...
"%JAVA_BIN%" -Dfile.encoding=UTF-8 -jar "ejecutable\BibliotecaEscolar.jar"
if errorlevel 1 (
    echo.
    echo [ERROR] La aplicacion finalizo con codigo de error %errorlevel%.
    pause
)
endlocal
