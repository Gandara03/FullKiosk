package com.example.androidkiosk

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidkiosk.ui.theme.WebViewKioskTheme

class PermissionFlow(private val activity: ComponentActivity) {
    
    private var onAllPermissionsGranted: (() -> Unit)? = null
    private var currentStep = 0
    private var permissionTimeout: android.os.Handler? = null
    
    companion object {
        private const val TAG = "PermissionFlow"
        private const val PERMISSION_TIMEOUT = 10000L // 10 segundos
    }
    
    enum class PermissionStep(val title: String, val description: String, val icon: String) {
        DEVICE_ADMIN(
            "Permisos de Administrador",
            "Necesarios para el modo kiosco y bloqueo total del dispositivo",
            "🔒"
        ),
        OVERLAY_PERMISSION(
            "Permisos de Superposición",
            "Permite bloquear la barra de notificaciones y navegación",
            "📱"
        ),
        LAUNCHER_PERMISSION(
            "Configurar como Launcher",
            "Establece esta app como la aplicación principal del dispositivo",
            "🏠"
        ),
        NETWORK_PERMISSION(
            "Permisos de Red",
            "Necesarios para cargar la página web",
            "🌐"
        )
    }
    
    fun startPermissionFlow(onComplete: () -> Unit) {
        onAllPermissionsGranted = onComplete
        currentStep = 0
        showPermissionScreen()
    }
    
    private fun showPermissionScreen() {
        activity.setContent {
            WebViewKioskTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    PermissionScreen(
                        currentStep = PermissionStep.values()[currentStep],
                        onGranted = { 
                            when (currentStep) {
                                0 -> checkDeviceAdminPermission()
                                1 -> checkOverlayPermission()
                                2 -> checkLauncherPermission()
                                3 -> proceedToNextStep() // Network permission se maneja automáticamente
                            }
                        },
                        onSkip = { proceedToNextStep() }
                    )
                }
            }
        }
    }
    
    private fun proceedToNextStep() {
        // Cancelar timeout si existe
        permissionTimeout?.removeCallbacksAndMessages(null)
        permissionTimeout = null
        
        currentStep++
        if (currentStep < PermissionStep.values().size) {
            showPermissionScreen()
        } else {
            // Todos los permisos han sido procesados
            Log.d(TAG, "Flujo de permisos completado")
            onAllPermissionsGranted?.invoke()
        }
    }
    
    private fun checkDeviceAdminPermission() {
        if (checkDeviceAdminStatus()) {
            proceedToNextStep()
        } else {
            // Mostrar instrucciones manuales solo si no están concedidos
            showDeviceAdminInstructions()
        }
    }
    
    private fun checkOverlayPermission() {
        if (checkOverlayPermissionStatus()) {
            proceedToNextStep()
        } else {
            // Mostrar instrucciones manuales solo si no están concedidos
            showOverlayInstructions()
        }
    }
    
    private fun checkLauncherPermission() {
        if (isDefaultLauncher()) {
            proceedToNextStep()
        } else {
            // Mostrar instrucciones manuales solo si no están configurados
            showLauncherInstructions()
        }
    }
    
    private fun showDeviceAdminInstructions() {
        val message = """
            🔒 Permisos de Administrador Requeridos
            
            Para configurar manualmente:
            
            1. Ve a Configuración > Seguridad
            2. Busca "Administradores del dispositivo"
            3. Selecciona "WebView Kiosk"
            4. Activa los permisos
            
            O también puedes ir a:
            Configuración > Aplicaciones > WebView Kiosk > Permisos
            
            Una vez configurado, regresa a la aplicación.
        """.trimIndent()
        
        showInstructionsDialog("Permisos de Administrador", message)
    }
    
    private fun showOverlayInstructions() {
        val message = """
            📱 Permisos de Superposición Requeridos
            
            Para configurar manualmente:
            
            1. Ve a Configuración > Aplicaciones
            2. Busca "WebView Kiosk"
            3. Toca "Permisos"
            4. Activa "Mostrar sobre otras aplicaciones"
            
            O también puedes ir a:
            Configuración > Aplicaciones > WebView Kiosk > Permisos > Superposición
            
            Una vez configurado, regresa a la aplicación.
        """.trimIndent()
        
        showInstructionsDialog("Permisos de Superposición", message)
    }
    
    private fun showLauncherInstructions() {
        val message = """
            🏠 Configurar como Launcher Requerido
            
            Para configurar manualmente:
            
            1. Ve a Configuración > Aplicaciones
            2. Busca "Launcher predeterminado"
            3. Selecciona "WebView Kiosk"
            4. Confirma la selección
            
            O también puedes ir a:
            Configuración > Aplicaciones > Configuración avanzada > Launcher predeterminado
            
            Una vez configurado, regresa a la aplicación.
        """.trimIndent()
        
        showInstructionsDialog("Configurar Launcher", message)
    }
    
    private fun showInstructionsDialog(title: String, message: String) {
        activity.setContent {
            WebViewKioskTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    InstructionsDialog(
                        title = title,
                        message = message,
                        onContinue = { proceedToNextStep() },
                        onRetry = { 
                            when (currentStep) {
                                0 -> checkDeviceAdminPermission()
                                1 -> checkOverlayPermission()
                                2 -> checkLauncherPermission()
                                else -> proceedToNextStep()
                            }
                        }
                    )
                }
            }
        }
    }
    
    private fun startPermissionTimeout() {
        permissionTimeout = android.os.Handler(android.os.Looper.getMainLooper())
        permissionTimeout?.postDelayed({
            Log.w(TAG, "Timeout esperando permiso, continuando...")
            Toast.makeText(activity, "⏰ Timeout esperando permiso, continuando...", Toast.LENGTH_LONG).show()
            proceedToNextStep()
        }, PERMISSION_TIMEOUT)
    }
    
    private fun requestDeviceAdminPermission() {
        try {
            val intent = Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            intent.putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN, 
                android.content.ComponentName(activity, DeviceAdminReceiver::class.java))
            intent.putExtra(android.app.admin.DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Se requieren permisos de administrador para el modo kiosco")
            activity.startActivityForResult(intent, 1)
            
            // Iniciar timeout
            startPermissionTimeout()
        } catch (e: Exception) {
            Log.e(TAG, "Error solicitando permisos de administrador", e)
            Toast.makeText(activity, "Error al abrir configuración de administrador", Toast.LENGTH_LONG).show()
            proceedToNextStep()
        }
    }
    
    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(activity)) {
                try {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${activity.packageName}")
                    )
                    activity.startActivityForResult(intent, 2)
                    
                    // Iniciar timeout
                    startPermissionTimeout()
                } catch (e: Exception) {
                    Log.e(TAG, "Error abriendo configuración de superposición", e)
                    Toast.makeText(activity, "Error al abrir configuración de superposición", Toast.LENGTH_LONG).show()
                    proceedToNextStep()
                }
            } else {
                Toast.makeText(activity, "Permisos de superposición ya concedidos", Toast.LENGTH_SHORT).show()
                proceedToNextStep()
            }
        } else {
            Toast.makeText(activity, "Permisos de superposición no necesarios en esta versión", Toast.LENGTH_SHORT).show()
            proceedToNextStep()
        }
    }
    
    private fun requestLauncherPermission() {
        try {
            // Intentar configurar automáticamente como launcher
            val intent = Intent(Settings.ACTION_HOME_SETTINGS)
            activity.startActivityForResult(intent, 3)
            
            // También mostrar instrucciones específicas
            Toast.makeText(activity, 
                "Selecciona 'WebView Kiosk' como launcher predeterminado", 
                Toast.LENGTH_LONG).show()
            
            // Iniciar timeout
            startPermissionTimeout()
        } catch (e: Exception) {
            Log.e(TAG, "Error abriendo configuración de launcher", e)
            Toast.makeText(activity, "Error al abrir configuración de launcher", Toast.LENGTH_LONG).show()
            proceedToNextStep()
        }
    }
    
    fun handleActivityResult(requestCode: Int, resultCode: Int) {
        when (requestCode) {
            1 -> { // Device Admin
                if (resultCode == Activity.RESULT_OK) {
                    Toast.makeText(activity, "✅ Permisos de administrador concedidos", Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "Permisos de administrador concedidos exitosamente")
                } else {
                    Toast.makeText(activity, "❌ Se requieren permisos de administrador para el modo kiosco", Toast.LENGTH_LONG).show()
                    Log.w(TAG, "Permisos de administrador denegados")
                }
                // Siempre proceder al siguiente paso
                proceedToNextStep()
            }
            2 -> { // Overlay Permission
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (Settings.canDrawOverlays(activity)) {
                        Toast.makeText(activity, "✅ Permisos de superposición concedidos", Toast.LENGTH_SHORT).show()
                        Log.d(TAG, "Permisos de superposición concedidos exitosamente")
                    } else {
                        Toast.makeText(activity, "❌ Se requieren permisos de superposición para bloquear la barra de notificaciones", Toast.LENGTH_LONG).show()
                        Log.w(TAG, "Permisos de superposición denegados")
                    }
                }
                proceedToNextStep()
            }
            3 -> { // Launcher Permission
                // Verificar si se configuró correctamente
                if (isDefaultLauncher()) {
                    Toast.makeText(activity, "✅ Launcher configurado correctamente", Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "Launcher configurado exitosamente")
                } else {
                    Toast.makeText(activity, 
                        "⚠️ Recuerda seleccionar 'WebView Kiosk' como launcher predeterminado en Configuración > Aplicaciones > Launcher predeterminado", 
                        Toast.LENGTH_LONG).show()
                    Log.w(TAG, "Launcher no configurado como predeterminado")
                }
                proceedToNextStep()
            }
        }
    }
    
    // Función para manejar el retorno de la actividad
    fun onResume() {
        // Verificar si acabamos de regresar de una configuración
        when (currentStep) {
            0 -> {
                if (checkDeviceAdminStatus()) {
                    proceedToNextStep()
                } else {
                    // Si no se concedieron los permisos, continuar sin mostrar popup
                    proceedToNextStep()
                }
            }
            1 -> {
                if (checkOverlayPermissionStatus()) {
                    proceedToNextStep()
                } else {
                    // Si no se concedieron los permisos, continuar sin mostrar popup
                    proceedToNextStep()
                }
            }
            2 -> {
                if (isDefaultLauncher()) {
                    proceedToNextStep()
                } else {
                    // Si no se configuró el launcher, continuar sin mostrar popup
                    proceedToNextStep()
                }
            }
        }
    }
    
    private fun isDefaultLauncher(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = activity.packageManager.resolveActivity(intent, 0)
        return resolveInfo?.activityInfo?.packageName == activity.packageName
    }
    
    private fun checkDeviceAdminStatus(): Boolean {
        val devicePolicyManager = activity.getSystemService(android.content.Context.DEVICE_POLICY_SERVICE) as android.app.admin.DevicePolicyManager
        val componentName = android.content.ComponentName(activity, DeviceAdminReceiver::class.java)
        return devicePolicyManager.isAdminActive(componentName)
    }
    
    private fun checkOverlayPermissionStatus(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(activity)
        } else {
            true // En versiones anteriores no se necesita
        }
    }
    
    private fun getPermissionStatusText(): String {
        return when (currentStep) {
            0 -> {
                if (checkDeviceAdminStatus()) {
                    "✅ Permisos de administrador ya concedidos"
                } else {
                    "❌ Permisos de administrador pendientes"
                }
            }
            1 -> {
                if (checkOverlayPermissionStatus()) {
                    "✅ Permisos de superposición ya concedidos"
                } else {
                    "❌ Permisos de superposición pendientes"
                }
            }
            2 -> {
                if (isDefaultLauncher()) {
                    "✅ Ya configurado como launcher predeterminado"
                } else {
                    "❌ No configurado como launcher predeterminado"
                }
            }
            3 -> {
                "🌐 Esperando conexión de red..."
            }
            else -> ""
        }
    }
}

@Composable
fun PermissionScreen(
    currentStep: PermissionFlow.PermissionStep,
    onGranted: () -> Unit,
    onSkip: () -> Unit
) {
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Ícono del paso actual
            Text(
                text = currentStep.icon,
                fontSize = 80.sp,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Título del paso
            Text(
                text = currentStep.title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Descripción
            Text(
                text = currentStep.description,
                fontSize = 16.sp,
                color = Color(0xFFCCCCCC),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            

            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Botón principal
            Button(
                onClick = onGranted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                )
            ) {
                Text(
                    text = when (currentStep) {
                        PermissionFlow.PermissionStep.DEVICE_ADMIN -> "Verificar Permisos de Administrador"
                        PermissionFlow.PermissionStep.OVERLAY_PERMISSION -> "Verificar Permisos de Superposición"
                        PermissionFlow.PermissionStep.LAUNCHER_PERMISSION -> "Verificar Configuración de Launcher"
                        PermissionFlow.PermissionStep.NETWORK_PERMISSION -> "Continuar"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Botón secundario
            OutlinedButton(
                onClick = onSkip,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFF888888)
                )
            ) {
                Text(
                    text = "Omitir por ahora",
                    fontSize = 16.sp
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Información adicional
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF2A2A2A)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "¿Por qué necesitamos estos permisos?",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = when (currentStep) {
                            PermissionFlow.PermissionStep.DEVICE_ADMIN -> 
                                "• Bloquear completamente el dispositivo\n" +
                                "• Prevenir salida de la aplicación\n" +
                                "• Controlar funciones del sistema"
                            PermissionFlow.PermissionStep.OVERLAY_PERMISSION ->
                                "• Ocultar barra de notificaciones\n" +
                                "• Bloquear gestos de navegación\n" +
                                "• Prevenir acceso a configuraciones"
                            PermissionFlow.PermissionStep.LAUNCHER_PERMISSION ->
                                "• Establecer como aplicación principal\n" +
                                "• Inicio automático al encender\n" +
                                "• Prevenir cambio de aplicación\n" +
                                "• Se abrirá la configuración de launcher"
                            PermissionFlow.PermissionStep.NETWORK_PERMISSION ->
                                "• Cargar la página web\n" +
                                "• Mantener conexión estable\n" +
                                "• Sincronizar datos"
                        },
                        fontSize = 12.sp,
                        color = Color(0xFFAAAAAA),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
} 

@Composable
fun InstructionsDialog(
    title: String,
    message: String,
    onContinue: () -> Unit,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Ícono de instrucciones
            Text(
                text = "📋",
                fontSize = 80.sp,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Título
            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Mensaje de instrucciones
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF2A2A2A)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = message,
                        fontSize = 14.sp,
                        color = Color(0xFFCCCCCC),
                        lineHeight = 20.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Botón de reintentar
            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                )
            ) {
                Text(
                    text = "Verificar de nuevo",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Botón de continuar
            OutlinedButton(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFF888888)
                )
            ) {
                Text(
                    text = "Continuar sin configurar",
                    fontSize = 16.sp
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Información adicional
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF2A2A2A)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "💡 Consejos:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "• Puedes configurar estos permisos más tarde\n" +
                                "• La aplicación funcionará con funcionalidad limitada\n" +
                                "• Para el modo kiosco completo, se requieren todos los permisos\n" +
                                "• Puedes volver a verificar en cualquier momento",
                        fontSize = 12.sp,
                        color = Color(0xFFAAAAAA),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
} 