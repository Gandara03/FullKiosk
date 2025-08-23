@echo off
echo ========================================
echo   Configurador Android Kiosco v1.0
echo   Version Java - Compilacion y Ejecucion
echo ========================================
echo.

REM Verificar si Java está instalado
java -version >nul 2>&1
if errorlevel 1 (
    echo ❌ Java no está instalado o no está en el PATH
    echo.
    echo Por favor instala Java desde: https://adoptium.net/
    echo Asegúrate de que JAVA_HOME esté configurado correctamente
    echo.
    pause
    exit /b 1
)

echo ✅ Java encontrado
java -version

echo.
echo 🔨 Compilando aplicación...
echo.

REM Compilar la aplicación
javac -encoding UTF-8 AndroidKioskConfigurator.java

if errorlevel 1 (
    echo ❌ Error durante la compilación
    echo.
    echo Verifica que:
    echo - Java esté instalado correctamente
    echo - El archivo AndroidKioskConfigurator.java esté presente
    echo - Tengas permisos de escritura en el directorio
    echo.
    pause
    exit /b 1
)

echo ✅ Compilación exitosa
echo.
echo 🚀 Ejecutando Configurador Android Kiosco...
echo.

REM Ejecutar la aplicación
java AndroidKioskConfigurator

echo.
echo 👋 Aplicación cerrada
pause
