package com.example.androidkiosk

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast

class NotificationBarOverlay(context: Context) : FrameLayout(context) {
    
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var isShowing = false
    
    init {
        // Configurar la vista para interceptar solo toques en la barra de notificaciones
        setOnTouchListener { _, event ->
            // Solo interceptar toques en la parte superior (barra de notificaciones)
            when (event.action) {
                MotionEvent.ACTION_DOWN,
                MotionEvent.ACTION_MOVE,
                MotionEvent.ACTION_UP -> {
                    // Verificar si el toque es en la parte superior (barra de notificaciones)
                    if (event.y < 100) { // Solo los primeros 100 píxeles
                        // Mostrar mensaje de bloqueo
                        Toast.makeText(context, "Notificaciones bloqueadas", Toast.LENGTH_SHORT).show()
                        // Consumir el evento solo si es en la barra de notificaciones
                        true
                    } else {
                        // Permitir el toque si no es en la barra de notificaciones
                        false
                    }
                }
                else -> false
            }
        }
        
        // Interceptar eventos de teclado
        isFocusable = true
        isFocusableInTouchMode = true
        requestFocus()
    }
    
    fun show() {
        if (isShowing) return
        
        val params = WindowManager.LayoutParams().apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = 100 // Altura específica para la barra de notificaciones
            type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            }
            flags = (WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                    or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                    or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
                    or WindowManager.LayoutParams.FLAG_LAYOUT_IN_OVERSCAN
                    or WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM)
            format = PixelFormat.TRANSLUCENT
            gravity = Gravity.TOP or Gravity.START // Posicionar en la parte superior
        }
        
        try {
            windowManager.addView(this, params)
            isShowing = true
        } catch (e: Exception) {
            // Ignorar errores de permisos
        }
    }
    
    fun hide() {
        if (!isShowing) return
        
        try {
            windowManager.removeView(this)
            isShowing = false
        } catch (e: Exception) {
            // Ignorar errores
        }
    }
    
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isShowing = false
    }
    
    // Interceptar eventos de teclado
    override fun dispatchKeyEvent(event: android.view.KeyEvent?): Boolean {
        // Bloquear todas las teclas de acceso rápido a notificaciones
        event?.let {
            when (it.keyCode) {
                android.view.KeyEvent.KEYCODE_NOTIFICATION,
                android.view.KeyEvent.KEYCODE_SYSTEM_NAVIGATION_UP,
                android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                    Toast.makeText(context, "Notificaciones bloqueadas", Toast.LENGTH_SHORT).show()
                    return true // Consumir el evento
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }
} 