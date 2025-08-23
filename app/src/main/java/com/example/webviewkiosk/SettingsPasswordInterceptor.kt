package com.example.androidkiosk

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import android.app.AlertDialog
import android.widget.EditText
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import java.util.*

class SettingsPasswordInterceptor(private val context: Context) {
    
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private var interceptorTimer: Timer? = null
    private val SETTINGS_PASSWORD = "Kiosk123"
    
    companion object {
        private const val TAG = "SettingsPasswordInterceptor"
    }
    
    fun startIntercepting() {
        stopIntercepting()
        
        interceptorTimer = Timer()
        interceptorTimer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                checkAndIntercept()
            }
        }, 50, 50) // Verificar cada 50ms
    }
    
    fun stopIntercepting() {
        interceptorTimer?.cancel()
        interceptorTimer = null
    }
    
    private fun checkAndIntercept() {
        try {
            val runningTasks = activityManager.getRunningTasks(1)
            if (runningTasks.isNotEmpty()) {
                val topActivity = runningTasks[0].topActivity
                if (topActivity != null && isSettingsApp(topActivity.packageName)) {
                    Log.d(TAG, "Ajustes detectado: ${topActivity.packageName}")
                    
                    // Ejecutar en el hilo principal
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        showPasswordDialog()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error en checkAndIntercept", e)
        }
    }
    
    private fun isSettingsApp(packageName: String): Boolean {
        return packageName.contains("settings") ||
               packageName.contains("systemui") ||
               packageName.contains("launcher") ||
               packageName.contains("quickstep") ||
               packageName == "com.android.settings" ||
               packageName == "com.android.systemui" ||
               packageName == "com.android.launcher" ||
               packageName == "com.google.android.apps.nexuslauncher"
    }
    
    private fun showPasswordDialog() {
        try {
            // Crear layout para el diálogo
            val layout = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(50, 50, 50, 50)
            }
            
            val titleText = TextView(context).apply {
                text = "🔒 Acceso Restringido"
                textSize = 18f
                setPadding(0, 0, 0, 20)
            }
            
            val messageText = TextView(context).apply {
                text = "Para acceder a Ajustes, ingresa la contraseña:"
                textSize = 14f
                setPadding(0, 0, 0, 20)
            }
            
            val passwordInput = EditText(context).apply {
                hint = "Contraseña"
                inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            
            layout.addView(titleText)
            layout.addView(messageText)
            layout.addView(passwordInput)
            
            val dialog = AlertDialog.Builder(context)
                .setView(layout)
                .setCancelable(false)
                .setPositiveButton("Acceder") { _, _ ->
                    val enteredPassword = passwordInput.text.toString()
                    if (enteredPassword == SETTINGS_PASSWORD) {
                        Toast.makeText(context, "✅ Acceso permitido", Toast.LENGTH_SHORT).show()
                        // Permitir acceso a ajustes
                    } else {
                        Toast.makeText(context, "❌ Contraseña incorrecta", Toast.LENGTH_SHORT).show()
                        forceReturnToKiosk()
                    }
                }
                .setNegativeButton("Cancelar") { _, _ ->
                    Toast.makeText(context, "❌ Acceso denegado", Toast.LENGTH_SHORT).show()
                    forceReturnToKiosk()
                }
                .create()
            
            dialog.show()
            
            // Enfocar el campo de contraseña
            passwordInput.requestFocus()
            
        } catch (e: Exception) {
            Log.e(TAG, "Error mostrando diálogo de contraseña", e)
            forceReturnToKiosk()
        }
    }
    
    private fun forceReturnToKiosk() {
        try {
            val intent = Intent(context, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
            intent.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            intent.addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
            context.startActivity(intent)
            
            // Intentar cerrar ajustes
            try {
                activityManager.killBackgroundProcesses("com.android.settings")
                activityManager.killBackgroundProcesses("com.android.systemui")
            } catch (e: Exception) {
                // Ignorar errores
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error forzando regreso", e)
        }
    }
} 