package com.example.androidkiosk

import android.content.Context
import android.graphics.Bitmap
import android.net.http.SslError
import android.os.Message
import android.view.View
import android.util.Log
import android.webkit.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

class KioskWebView(context: Context) : WebView(context) {
    
    companion object {
        private const val PAGE_LOAD_TIMEOUT = 120 * 1000L // 120 segundos
    }
    
    private var timeoutHandler: android.os.Handler? = null
    private var timeoutRunnable: Runnable? = null
    
    init {
        // Forzar aceleración por hardware
        try { 
            setLayerType(View.LAYER_TYPE_HARDWARE, null) 
        } catch (_: Exception) {}
        
        // Configurar el WebView
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            setSupportMultipleWindows(true)
            builtInZoomControls = false
            displayZoomControls = false
            loadWithOverviewMode = true
            useWideViewPort = true
            allowFileAccess = true
            allowContentAccess = true
            allowFileAccessFromFileURLs = true
            allowUniversalAccessFromFileURLs = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
            cacheMode = WebSettings.LOAD_DEFAULT
            setRenderPriority(WebSettings.RenderPriority.HIGH)
            loadsImagesAutomatically = true
            blockNetworkImage = false
            blockNetworkLoads = false
            mediaPlaybackRequiresUserGesture = false
            javaScriptCanOpenWindowsAutomatically = true
        }
        
        // Configurar WebViewClient
        webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                Log.d("KioskWebView", "Página iniciando: $url")
                resetTimeout()
            }
            
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                Log.d("KioskWebView", "Página terminada: $url")
                resetTimeout()
                
                // Para Apps Script, verificar contenido después de delay
                if (url?.contains("script.google.com") == true) {
                    // Inyectar CSS mínimo para forzar visibilidad y altura
                    view?.evaluateJavascript("""
                        (function(){
                          try {
                            if (!document.getElementById('kiosk-css')){
                              var s=document.createElement('style');
                              s.id='kiosk-css';
                              s.textContent='html,body{height:100%!important;min-height:100vh!important;overflow:auto!important} *{visibility:visible!important;opacity:1!important}';
                              document.head.appendChild(s);
                            }
                          } catch(e){}
                        })();
                    """.trimIndent(), null)

                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        view?.evaluateJavascript("document.body.innerHTML.length") { result ->
                            val contentLength = result?.toIntOrNull() ?: 0
                            Log.d("KioskWebView", "Contenido Apps Script: $contentLength caracteres")
                            
                            if (contentLength < 100) {
                                Log.w("KioskWebView", "Apps Script parece vacío, reintentando")
                                view?.reload()
                            }
                        }
                    }, 5000) // 5 segundos
                }
            }
            
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                Log.d("KioskWebView", "Intentando cargar URL (legacy): $url")
                resetTimeout()
                val target = url ?: return false
                val allow = isAllowedMainFrameUrl(target)
                if (!allow) {
                    Log.w("KioskWebView", "Bloqueado (legacy): $target -> regreso a HOME")
                    view?.loadUrl(KioskViewModel.HOME_URL)
                }
                return !allow
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val target = request?.url?.toString() ?: return false
                val isMain = request?.isForMainFrame == true
                Log.d("KioskWebView", "Intentando cargar URL: $target (main=$isMain)")
                resetTimeout()
                if (!isMain) return false // permitir recursos/iframes
                val allow = isAllowedMainFrameUrl(target)
                if (!allow) {
                    Log.w("KioskWebView", "Bloqueado: $target -> regreso a HOME")
                    view?.loadUrl(KioskViewModel.HOME_URL)
                }
                return !allow
            }
            
            override fun onReceivedError(view: WebView?, errorCode: Int, description: String?, failingUrl: String?) {
                super.onReceivedError(view, errorCode, description, failingUrl)
                Log.e("KioskWebView", "Error: $errorCode - $description en $failingUrl")
            }
            
            override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
                Log.w("KioskWebView", "Error SSL ignorado: ${error?.toString()}")
                handler?.proceed()
            }
            
            override fun onReceivedClientCertRequest(view: WebView?, request: ClientCertRequest?) {
                Log.d("KioskWebView", "Solicitud de certificado cancelada")
                request?.cancel()
            }
            
            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                Log.d("KioskWebView", "Request: ${request?.url} - Method: ${request?.method}")
                return super.shouldInterceptRequest(view, request)
            }
            
            override fun onLoadResource(view: WebView?, url: String?) {
                Log.d("KioskWebView", "Cargando recurso: $url")
                super.onLoadResource(view, url)
            }
        }
        
        // Configurar WebChromeClient
        webChromeClient = object : WebChromeClient() {
            override fun onCreateWindow(view: WebView?, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message?): Boolean {
                Log.d("KioskWebView", "Nueva ventana solicitada, redirigiendo")
                
                val newWebView = WebView(context)
                newWebView.settings.javaScriptEnabled = true
                newWebView.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                        this@KioskWebView.loadUrl(url ?: "")
                        return true
                    }
                }
                
                val transport = resultMsg?.obj as? WebView.WebViewTransport
                transport?.webView = newWebView
                resultMsg?.sendToTarget()
                
                return true
            }
            
            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                consoleMessage?.apply {
                    Log.d("KioskWebView", "JS Console: ${message()} -- From line ${lineNumber()} of ${sourceId()}")
                }
                return super.onConsoleMessage(consoleMessage)
            }
        }
        
        // Habilitar debugging
        WebView.setWebContentsDebuggingEnabled(true)
        
        // Habilitar cookies (incluye terceros) para login de Google / Apps Script
        kotlin.runCatching {
            val cookieManager = CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            cookieManager.setAcceptThirdPartyCookies(this, true)
        }

        // Bloquear acciones de usuario como clic largo/selección
		isLongClickable = false
		setOnLongClickListener { true }

        // Cargar URL inicial
        loadUrl(KioskViewModel.HOME_URL)
    }
    
    private fun resetTimeout() {
        timeoutRunnable?.let { timeoutHandler?.removeCallbacks(it) }
        timeoutRunnable = Runnable {
            val currentUrl = this.url ?: ""
            // No recargar en dominios de Google; extender timeout
            if (currentUrl.contains("accounts.google.com") || currentUrl.contains("script.google.com") || currentUrl.contains("google.com")) {
                Log.d("KioskWebView", "Timeout en dominio Google; no recargo, extiendo timeout")
                // Reprogramar timeout
                resetTimeout()
                return@Runnable
            }
            // Verificar si la página está realmente vacía antes de recargar
            try {
                this.evaluateJavascript("document.body && document.body.innerHTML ? document.body.innerHTML.length : 0") { result ->
                    val length = result?.toIntOrNull() ?: 0
                    if (length < 100) {
                        Log.w("KioskWebView", "Timeout con contenido bajo ($length), recargando página")
                        this.reload()
                    } else {
                        Log.d("KioskWebView", "Timeout pero hay contenido ($length), no recargo")
                        resetTimeout()
                    }
                }
            } catch (_: Exception) {
                Log.w("KioskWebView", "Timeout y no se pudo evaluar contenido, recargando")
                this.reload()
            }
        }
        timeoutHandler = android.os.Handler(android.os.Looper.getMainLooper())
        timeoutHandler?.postDelayed(timeoutRunnable!!, PAGE_LOAD_TIMEOUT)
    }
    
    override fun onDetachedFromWindow() {
        timeoutRunnable?.let { timeoutHandler?.removeCallbacks(it) }
        super.onDetachedFromWindow()
    }

	private fun isAllowedMainFrameUrl(targetUrl: String): Boolean {
		return try {
			val uri = android.net.Uri.parse(targetUrl)
			val host = uri.host ?: return false
			// Permitir solo Apps Script y flujo de login de Google en el marco principal
			when {
				host.endsWith("script.google.com") -> true
				host == "accounts.google.com" || host.endsWith(".google.com") -> true
				// Permitir el dominio del panel
				host == "kiosk.example.com" || host.endsWith(".kiosk.example.com") -> true
				// Permitir explícitamente la HOME_URL como fallback
				else -> targetUrl == KioskViewModel.HOME_URL
			}
		} catch (_: Exception) { false }
	}
} 