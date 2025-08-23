package com.example.androidkiosk

import android.webkit.WebView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Timer
import java.util.TimerTask

class KioskViewModel : ViewModel() {
    
    companion object {
        const val HOME_URL = "https://example.com/kiosk"
        const val RELOAD_INTERVAL = 30 * 60 * 1000L // 30 minutos en milisegundos
    }
    
    private var webView: WebView? = null
    private var timer: Timer? = null
    private var isReloading = false
    
    fun setWebView(webView: WebView) {
        this.webView = webView
        startAutoReloadTimer()
    }
    
    private fun startAutoReloadTimer() {
        timer?.cancel()
        timer = Timer()
        
        timer?.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                if (!isReloading) {
                    reloadToHome()
                }
            }
        }, RELOAD_INTERVAL, RELOAD_INTERVAL)
    }
    
    private fun reloadToHome() {
        if (isReloading) return
        
        isReloading = true
        webView?.post {
            try {
                webView?.loadUrl(HOME_URL)
            } finally {
                // Resetear el flag después de un breve delay
                webView?.postDelayed({
                    isReloading = false
                }, 2000) // 2 segundos de delay
            }
        }
    }
    
    fun loadHomePage() {
        if (!isReloading) {
            webView?.loadUrl(HOME_URL)
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        timer?.cancel()
        timer = null
        isReloading = false
    }
} 