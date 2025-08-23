package com.example.androidkiosk

import android.os.Bundle
import androidx.activity.ComponentActivity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import android.view.KeyEvent
import android.app.AlertDialog
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.provider.Settings
import android.os.PowerManager
import android.content.IntentFilter
import android.content.BroadcastReceiver

class MainActivity : ComponentActivity() {
    private lateinit var deviceOwnerManager: DeviceOwnerManager
    private lateinit var kioskModeManager: KioskModeManager
    private var volumeUpPressCount = 0
    private var lastVolumeUpPressTime = 0L
    private lateinit var powerManager: PowerManager
    private lateinit var screenWakeReceiver: BroadcastReceiver
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
		// Pantalla completa básica
		window.setFlags(
			android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN,
			android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN
		)

		// Inicializar y configurar modo kiosco / lock task
		deviceOwnerManager = DeviceOwnerManager(this)
		deviceOwnerManager.initialize()
		
		// Si somos Device Owner, configurar dispositivo para kiosko completo
		if (deviceOwnerManager.isDeviceOwner()) {
			deviceOwnerManager.configureDeviceForKiosk()
			// El pinning automático se iniciará desde DeviceOwnerManager
		} else {
			// Fallback a modo manual si no somos Device Owner
			deviceOwnerManager.enableLockTaskMode()
			kioskModeManager = KioskModeManager(this)
			kioskModeManager.enableKioskMode()
			// Intentar entrar en LockTask (screen pinning) automáticamente
			startLockTaskSafely()
		}

		// Iniciar servicio de kiosco para mantener la app en foreground
		try {
			startService(Intent(this, KioskService::class.java))
		} catch (_: Exception) {}
		
		// Iniciar servicio de pantalla siempre encendida
		try {
			startService(Intent(this, ScreenWakeService::class.java))
		} catch (_: Exception) {}

		// Incrustar WebView propio (kiosk)
		setContentView(KioskWebView(this))
		
		// Configurar pantalla siempre encendida
		setupScreenAlwaysOn()
    }
    
    override fun onBackPressed() {
		// Bloquear botón atrás
		return
    }

	override fun onResume() {
		super.onResume()
		
		// Si somos Device Owner, forzar pinning automático
		if (deviceOwnerManager.isDeviceOwner()) {
			deviceOwnerManager.forcePinning()
		} else {
			// Fallback a modo manual
			startLockTaskSafely()
		}
		
		// Reforzar pantalla siempre encendida
		forceScreenOn()
		// Configurar pantalla siempre encendida nuevamente
		setupScreenAlwaysOn()
	}

	override fun onDestroy() {
		super.onDestroy()
		// Liberar recursos de pantalla
		releaseWakeLock()
		try {
			unregisterReceiver(screenWakeReceiver)
		} catch (e: Exception) {
			// Ignorar errores si el receiver no está registrado
		}
	}

	override fun onPause() {
		super.onPause()
		// Asegurar que la pantalla permanezca encendida incluso en pausa
		forceScreenOn()
	}

	override fun onStop() {
		super.onStop()
		// Reforzar pantalla encendida antes de detenerse
		forceScreenOn()
	}

	override fun dispatchKeyEvent(event: KeyEvent): Boolean {
		// Detectar 5 pulsaciones de Volumen Arriba para mostrar salida con contraseña
		if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP && event.action == KeyEvent.ACTION_DOWN) {
			val now = System.currentTimeMillis()
			volumeUpPressCount = if (now - lastVolumeUpPressTime <= 2000) {
				volumeUpPressCount + 1
			} else {
				1
			}
			lastVolumeUpPressTime = now
			if (volumeUpPressCount >= 5) {
				volumeUpPressCount = 0
				showPasswordExitDialog()
			}
			return true
		}
		return super.dispatchKeyEvent(event)
	}

	private fun showPasswordExitDialog() {
		try {
			val container = LinearLayout(this).apply {
				orientation = LinearLayout.VERTICAL
				setPadding(48, 24, 48, 0)
			}

			val messageView = TextView(this).apply {
				text = (
					"Ingrese contraseña para salir y abrir configuración de Launcher.\n\n" +
					"Luego deberá asignar estos permisos/configuraciones:\n" +
					"• Establecer otro Launcher como predeterminado\n" +
					"• Permitir superposición (Mostrar sobre otras apps) si se solicita\n" +
					"• Excluir de optimizaciones de batería\n" +
					"• Confirmar permisos de administrador del dispositivo (si aplica)"
				)
			}
			val input = EditText(this).apply {
				hint = "Contraseña"
				isSingleLine = true
				inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
			}
			container.addView(messageView)
			container.addView(input)

			AlertDialog.Builder(this)
				.setTitle("Salir de modo kiosko")
				.setView(container)
				.setPositiveButton("Aceptar") { dialog, _ ->
					val pass = input.text?.toString() ?: ""
					if (pass == "Kiosk123") {
						Toast.makeText(this, "Acceso concedido", Toast.LENGTH_SHORT).show()
						exitKioskAndOpenLauncherSettings()
						dialog.dismiss()
					} else {
						Toast.makeText(this, "Contraseña incorrecta", Toast.LENGTH_SHORT).show()
					}
				}
				.setNegativeButton("Cancelar", null)
				.setCancelable(true)
				.show()
		} catch (_: Exception) {}
	}

	private fun exitKioskAndOpenLauncherSettings() {
		try { stopLockTask() } catch (_: Exception) {}
		try { stopService(Intent(this, KioskService::class.java)) } catch (_: Exception) {}
		try { stopService(Intent(this, ScreenWakeService::class.java)) } catch (_: Exception) {}

		// Intentar abrir pantalla de configuración de Launcher/Apps predeterminadas
		val intents = listOf(
			Intent(Settings.ACTION_HOME_SETTINGS),
			Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
			Intent(Settings.ACTION_SETTINGS)
		)
		for (intent in intents) {
			try {
				intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
				startActivity(intent)
				return
			} catch (_: Exception) { /* probar siguiente */ }
		}
		Toast.makeText(this, "No se pudo abrir Ajustes. Intente manualmente.", Toast.LENGTH_LONG).show()
	}

	private fun startLockTaskSafely() {
		try {
			val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
			val inLockTask = try {
				// Disponible desde API 23
				val stateField = ActivityManager::class.java.getDeclaredField("lockTaskModeState")
				val state = stateField.getInt(am)
				state != ActivityManager.LOCK_TASK_MODE_NONE
			} catch (_: Exception) {
				false
			}
			if (!inLockTask) {
				startLockTask()
			}
		} catch (se: SecurityException) {
			// Si no somos Device Owner, Android puede requerir confirmación del usuario
			Toast.makeText(this, "Activa Device Owner para anclado automático", Toast.LENGTH_SHORT).show()
		} catch (_: Exception) { }
	}

	private fun setupScreenAlwaysOn() {
		try {
			// Configurar pantalla siempre encendida con múltiples flags
			window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
			window.addFlags(android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
			window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
			window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
			
			// Obtener PowerManager para WakeLock
			powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
			
			// Crear WakeLock más potente para mantener CPU y pantalla encendida
			wakeLock = powerManager.newWakeLock(
				PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP or PowerManager.ON_AFTER_RELEASE,
				"SalaBrasil::ScreenWakeLock"
			)
			wakeLock?.acquire(10*60*1000L) // 10 minutos timeout
			
			// Crear WakeLock adicional para CPU
			val cpuWakeLock = powerManager.newWakeLock(
				PowerManager.PARTIAL_WAKE_LOCK,
				"SalaBrasil::CPUWakeLock"
			)
			cpuWakeLock.acquire()
			
			// Registrar receiver para interceptar eventos de pantalla
			screenWakeReceiver = object : BroadcastReceiver() {
				override fun onReceive(context: Context?, intent: Intent?) {
					when (intent?.action) {
						Intent.ACTION_SCREEN_OFF -> {
							// Forzar encendido inmediatamente
							forceScreenOn()
							// Programar verificación adicional
							android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
								forceScreenOn()
							}, 1000)
						}
						Intent.ACTION_USER_PRESENT -> {
							// Usuario presente, reforzar encendido
							forceScreenOn()
						}
						Intent.ACTION_SCREEN_ON -> {
							// Reforzar flags cuando la pantalla se enciende
							forceScreenOn()
						}
					}
				}
			}
			
			val filter = IntentFilter().apply {
				addAction(Intent.ACTION_SCREEN_OFF)
				addAction(Intent.ACTION_USER_PRESENT)
				addAction(Intent.ACTION_SCREEN_ON)
			}
			registerReceiver(screenWakeReceiver, filter)
			
			// Configurar timer para verificar periódicamente que la pantalla esté encendida
			setupScreenOnTimer()
			
		} catch (e: Exception) {
			// Ignorar errores de permisos
		}
	}

	private fun setupScreenOnTimer() {
		// Timer que verifica cada 5 segundos que la pantalla esté encendida
		android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(object : Runnable {
			override fun run() {
				try {
					if (!powerManager.isInteractive) {
						// Si la pantalla no está interactiva, forzar encendido
						forceScreenOn()
					}
					// Reforzar flags de pantalla
					window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
					window.addFlags(android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
					
					// Verificar WakeLock
					if (wakeLock?.isHeld == false) {
						wakeLock?.acquire(10*60*1000L)
					}
				} catch (e: Exception) {
					// Ignorar errores
				}
				// Programar siguiente verificación
				android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(this, 5000)
			}
		}, 5000)
	}

	private fun forceScreenOn() {
		try {
			// Forzar encendido de pantalla con múltiples métodos
			window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
			window.addFlags(android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
			window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
			window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
			
			// Adquirir WakeLock si no está activo
			if (wakeLock?.isHeld == false) {
				wakeLock?.acquire(10*60*1000L)
			}
			
			// Intentar despertar la pantalla usando PowerManager
			if (powerManager.isInteractive.not()) {
				val newWakeLock = powerManager.newWakeLock(
					PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
					"SalaBrasil::ForceWakeLock"
				)
				newWakeLock.acquire(1000) // 1 segundo
				newWakeLock.release()
			}
			
		} catch (e: Exception) {
			// Ignorar errores
		}
	}

	private fun releaseWakeLock() {
		try {
			if (wakeLock?.isHeld == true) {
				wakeLock?.release()
			}
		} catch (e: Exception) {
			// Ignorar errores
		}
	}
}