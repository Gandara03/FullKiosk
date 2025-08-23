@echo off
echo ========================================
echo   Creando JAR Ejecutable
echo   Configurador Android Kiosco v1.0
echo ========================================
echo.

REM Verificar si Java está instalado
java -version >nul 2>&1
if errorlevel 1 (
    echo ❌ Java no está instalado
    pause
    exit /b 1
)

echo ✅ Java encontrado
echo.
echo 🔨 Compilando aplicación...
javac -encoding UTF-8 AndroidKioskConfigurator.java

if errorlevel 1 (
    echo ❌ Error en compilación
    pause
    exit /b 1
)

echo ✅ Compilación exitosa
echo.
echo 📦 Creando JAR ejecutable...

REM Crear archivo MANIFEST.MF
echo Main-Class: AndroidKioskConfigurator > MANIFEST.MF
echo Class-Path: . >> MANIFEST.MF

REM Crear JAR
jar cfm AndroidKioskConfigurator.jar MANIFEST.MF *.class

if errorlevel 1 (
    echo ❌ Error creando JAR
    pause
    exit /b 1
)

echo ✅ JAR creado exitosamente: AndroidKioskConfigurator.jar
echo.
echo 🧹 Limpiando archivos temporales...
del *.class
del MANIFEST.MF

echo ✅ Limpieza completada
echo.
echo 🚀 Para ejecutar: java -jar AndroidKioskConfigurator.jar
echo.
pause
