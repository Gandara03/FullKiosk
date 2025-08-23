# 🔧 Android Kiosk APK Generator v1.0

Una aplicación de escritorio **nativa en Java** que permite configurar y construir automáticamente tu aplicación Android Kiosco, cambiando la URL de home, nombre de la aplicación y generando el APK final.

## ✨ **Características**

- **🎯 Interfaz Visual**: Aplicación de escritorio con Swing (Java)
- **🌐 Cambio de URL**: Modifica la URL de home en `KioskViewModel.kt`
- **📱 Cambio de Nombre**: Actualiza el nombre de la app en `strings.xml`
- **📦 Gestión de Versiones**: Modifica versionCode y versionName
- **🔨 Build Automático**: Ejecuta Gradle y genera APK
- **💾 Backup Automático**: Crea respaldos antes de modificar archivos
- **📋 Logs en Tiempo Real**: Monitorea todo el proceso de build

## 🚀 **Instalación y Uso**

## 📋 **REQUISITOS PREVIOS COMPLETOS**

### **🖥️ Sistema Operativo**
- **Windows 10/11** (64-bit)
- **8GB RAM mínimo** (16GB recomendado)
- **10GB espacio libre** en disco

### **☕ Java Development Kit (JDK)**
- **JDK 21** (recomendado) o JDK 17+
- **Descargar desde**: [Eclipse Adoptium](https://adoptium.net/) o [Oracle JDK](https://www.oracle.com/java/technologies/downloads/)
- **Instalación**: Ejecutar como administrador

#### **🔧 Configuración de Variables de Entorno Java**
1. **Abrir PowerShell como Administrador**
2. **Configurar JAVA_HOME**:
   ```powershell
   setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot" /M
   ```
3. **Agregar Java al PATH**:
   ```powershell
   setx PATH "%PATH%;%JAVA_HOME%\bin" /M
   ```
4. **Verificar instalación**:
   ```powershell
   java -version
   javac -version
   ```

### **🤖 Android Development Environment**
- **Android Studio** (recomendado) o **Android SDK Command Line Tools**
- **Android SDK API 36** (Android 14)
- **Build Tools 34.0.0+**

#### **🔧 Configuración de Variables de Entorno Android**
1. **Crear archivo `local.properties`** en la raíz del proyecto:
   ```properties
   sdk.dir=C:\\Users\\[TuUsuario]\\AppData\\Local\\Android\\Sdk
   ```
2. **Ubicaciones típicas del SDK**:
   - `C:\Users\[Usuario]\AppData\Local\Android\Sdk`
   - `C:\Program Files\Android\Android Studio\Sdk`
   - `C:\Android\Sdk`

### **📱 Proyecto Android**
- **Estructura estándar** de proyecto Android
- **Gradle Wrapper** (`gradlew.bat` presente)
- **Archivos de configuración** válidos:
  - `app/build.gradle.kts`
  - `settings.gradle.kts`
  - `gradle.properties`

### **🧹 Reseteo de Fábrica (Opcional pero Recomendado)**
Si tienes problemas con el entorno:

1. **Desinstalar Java completamente**:
   - Panel de Control → Programas → Desinstalar
   - Eliminar carpetas residuales en `C:\Program Files\Java`

2. **Desinstalar Android Studio/SDK**:
   - Panel de Control → Programas → Desinstalar
   - Eliminar carpetas en `%USERPROFILE%\AppData\Local\Android`

3. **Limpiar variables de entorno**:
   - Sistema → Variables de entorno → Eliminar JAVA_HOME y ANDROID_HOME

4. **Reiniciar sistema**

5. **Reinstalar en orden**:
   - JDK 21 (Eclipse Adoptium)
   - Android Studio
   - Configurar variables de entorno

### **✅ Verificación de Instalación**
```powershell
# Verificar Java
java -version
javac -version
echo $env:JAVA_HOME

# Verificar Android SDK
dir "C:\Users\$env:USERNAME\AppData\Local\Android\Sdk"

# Verificar Gradle
.\gradlew.bat --version
```

### **Requisitos Previos**
- **Java 8+** instalado (JDK recomendado)
- **Proyecto Android** con estructura estándar

### **Opción 1: Compilación y Ejecución Directa**

1. **Doble clic** en `compile_and_run.bat`
2. Se compilará y ejecutará automáticamente

### **Opción 2: Crear JAR Ejecutable**

1. **Doble clic** en `create_jar.bat`
2. Se generará `AndroidKioskConfigurator.jar`
3. **Ejecutar**: `java -jar AndroidKioskConfigurator.jar`

### **Opción 3: Compilación Manual**
```bash
# Compilar
javac -encoding UTF-8 AndroidKioskConfigurator.java

# Ejecutar
java AndroidKioskConfigurator
```

## 📖 **Guía de Uso**

### **1. Seleccionar Proyecto**
- Haz clic en **"Examinar"** para seleccionar tu proyecto Android
- La aplicación detectará automáticamente la estructura del proyecto

### **2. Configurar Aplicación**
- **🌐 URL de Home**: La URL que se cargará al iniciar la app
- **📱 Nombre de la App**: Nombre visible en el dispositivo
- **📦 Package Name**: Identificador único de la aplicación
- **🔢 Version Code**: Número de versión interno
- **🏷️ Version Name**: Nombre de versión visible

### **3. Guardar Configuración**
- Haz clic en **"💾 Guardar Configuración"**
- Se crearán backups automáticamente
- Los archivos se actualizarán con los nuevos valores

### **4. Construir APK**
- Haz clic en **"🔨 Construir APK"**
- La aplicación ejecutará `./gradlew assembleRelease`
- El APK se generará y se copiará al directorio raíz del proyecto

## 🔧 **Archivos Modificados**

La aplicación modifica automáticamente estos archivos:

### **`app/src/main/java/com/example/webviewkiosk/KioskViewModel.kt`**
```kotlin
companion object {
    const val HOME_URL = "https://tu-nueva-url.com"  // ← Modificado
    const val RELOAD_INTERVAL = 30 * 60 * 1000L
}
```

### **`app/src/main/res/values/strings.xml`**
```xml
<resources>
    <string name="app_name">Tu Nuevo Nombre</string>  <!-- ← Modificado -->
</resources>
```

### **`app/build.gradle.kts`**
```kotlin
android {
    defaultConfig {
        applicationId = "com.example.webviewkiosk"  // ← Modificado
        versionCode = 4                              // ← Modificado
        versionName = "1.3"                          // ← Modificado
    }
}
```

## 🛡️ **Sistema de Backup**

Antes de modificar cualquier archivo, la aplicación crea automáticamente:

- **Carpeta**: `backup_config/` en el directorio del proyecto
- **Archivos**: `.backup` de todos los archivos modificados
- **Restauración**: Puedes restaurar manualmente desde los backups

## 🚨 **Solución de Problemas Comunes**

### **❌ Error: "javac no se reconoce como comando interno o externo"**
**Causa**: Java no está en el PATH o JAVA_HOME incorrecto
**Solución**:
```powershell
# Verificar JAVA_HOME
echo $env:JAVA_HOME

# Si está vacío o incorrecto, configurar:
setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot" /M
setx PATH "%PATH%;%JAVA_HOME%\bin" /M

# Abrir nueva terminal y verificar:
java -version
javac -version
```

### **❌ Error: "SDK location not found"**
**Causa**: Falta archivo `local.properties` o ANDROID_HOME incorrecto
**Solución**:
1. Crear archivo `local.properties` en la raíz del proyecto
2. Agregar ruta del SDK:
   ```properties
   sdk.dir=C:\\Users\\[TuUsuario]\\AppData\\Local\\Android\\Sdk
   ```

### **❌ Error: "BUILD FAILED - lintVitalAnalyzeRelease FAILED"**
**Causa**: Lint falla en builds de release
**Solución**: Ya incluida en `app/build.gradle.kts`:
```kotlin
lint {
    checkReleaseBuilds = false
    abortOnError = false
}
```

### **❌ Error: "JAVA_HOME is set to an invalid directory"**
**Causa**: JAVA_HOME apunta a JRE en lugar de JDK
**Solución**:
```powershell
# Verificar que JAVA_HOME apunte a JDK, no JRE
setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot" /M

# NO usar:
# ❌ C:\Program Files\Java\jre-1.8
# ❌ C:\Program Files\Eclipse Adoptium\jre-21.0.8.9-hotspot
```

### **❌ Error: "Error calling tool: The specified string was not found"**
**Causa**: Archivo modificado manualmente o cambios no aplicados
**Solución**: Recompilar la aplicación Java:
```bash
javac -encoding UTF-8 AndroidKioskConfigurator.java
```

### **✅ Verificación Rápida del Entorno**
```powershell
# 1. Verificar Java
java -version && javac -version

# 2. Verificar JAVA_HOME
echo $env:JAVA_HOME

# 3. Verificar Android SDK
dir "C:\Users\$env:USERNAME\AppData\Local\Android\Sdk"

# 4. Verificar Gradle
.\gradlew.bat --version

# 5. Verificar local.properties
Get-Content local.properties
```

## 📋 **Logs y Monitoreo**

La aplicación incluye un sistema de logs en tiempo real que muestra:

- ✅ Operaciones exitosas
- ❌ Errores y problemas
- 🔨 Progreso del build
- 📱 Información del APK generado
- 💾 Operaciones de backup

## 🚨 **Solución de Problemas**

### **Error: "Java no está instalado"**
- Instala Java desde [adoptium.net](https://adoptium.net/)
- Asegúrate de que `JAVA_HOME` esté configurado
- Verifica que `java` esté en el PATH

### **Error: "No se encontró gradlew"**
- Verifica que el proyecto tenga la estructura estándar de Android
- Asegúrate de que `gradlew` o `gradlew.bat` esté en el directorio raíz

### **Error durante el build**
- Revisa los logs para identificar el problema específico
- Verifica que el proyecto compile correctamente en Android Studio
- Asegúrate de que todas las dependencias estén configuradas

### **Error de compilación Java**
- Verifica que tengas Java 8+ instalado
- Asegúrate de que `javac` esté disponible
- Verifica permisos de escritura en el directorio

## 🔄 **Flujo de Trabajo Recomendado**

1. **Desarrollo**: Usa Android Studio para desarrollo y pruebas
2. **Configuración**: Usa esta herramienta para cambiar URLs y nombres
3. **Build**: Genera APKs de release automáticamente
4. **Distribución**: Instala los APKs en dispositivos objetivo

## 📁 **Estructura de Archivos**

```
📁 Tu_Proyecto/
├── 🔧 AndroidKioskConfigurator.java      # Aplicación principal (Java)
├── 🪟 compile_and_run.bat                # Script Windows
├── 🪟 create_jar.bat                     # Crear JAR Windows
├── 📖 README.md                          # Esta documentación
├── 📦 AndroidKioskConfigurator.jar       # JAR ejecutable (generado)
└── 📁 backup_config/                      # Backups automáticos
    ├── strings.xml.backup
    ├── KioskViewModel.kt.backup
    └── build.gradle.kts.backup
```

## 🎯 **Casos de Uso**

- **🔄 Cambio Rápido de URLs**: Para diferentes clientes o entornos
- **📱 Personalización de Marcas**: Cambiar nombres y versiones
- **🚀 Builds Automatizados**: Generar APKs sin Android Studio
- **👥 Equipos de Desarrollo**: Herramienta para no desarrolladores
- **🏭 Producción**: Generar builds finales para distribución

## 🔧 **Personalización Avanzada**

### **Modificar Archivos de Configuración**
Puedes editar `AndroidKioskConfigurator.java` para:

- Agregar más campos de configuración
- Modificar otros archivos del proyecto
- Cambiar la lógica de build
- Personalizar la interfaz de usuario

### **Agregar Validaciones**
```java
private boolean validateUrl(String url) {
    // Validar formato de URL
    String pattern = "^https?://.+";
    return url.matches(pattern);
}
```

### **Agregar Nuevos Campos**
```java
// En createAppConfigPanel()
gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
panel.add(new JLabel("🔑 API Key:"), gbc);
gbc.gridx = 1; gbc.weightx = 1.0;
JTextField apiKeyField = new JTextField(40);
panel.add(apiKeyField, gbc);
```

## 📞 **Soporte**

Si encuentras problemas:

1. **Revisa los logs** en la aplicación
2. **Verifica la estructura** del proyecto Android
3. **Comprueba que Java** esté instalado correctamente
4. **Asegúrate de que Gradle** funcione en el proyecto

## 📄 **Licencia**

Esta herramienta está diseñada para uso interno y comercial. Todos los derechos reservados.

---

**¡Disfruta configurando y construyendo tu aplicación Android Kiosco con Java nativo! 🚀**
