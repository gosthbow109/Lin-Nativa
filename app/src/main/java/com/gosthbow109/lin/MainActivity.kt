package com.gosthbow109.lin

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class LinEscuchaService : Service() {
    private var recognizer: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var activo = false
    private val disparadores = listOf("ey lin", "ey lynn", "oye lin", "oye lynn", "hey lin", "hey lynn", "hey lean", "ay lin", "elin")

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel("lin_voz", "LIN Escucha Activa", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(ch)
            val notif = Notification.Builder(this, "lin_voz")
                .setContentTitle("LIN te escucha")
                .setContentText("Di 'Ey Lin' o 'Oye Lin' para abrir")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .build()
            startForeground(1, notif)
        }
        activo = true
        escucharEnSegundoPlano()
        return START_STICKY
    }

    private fun abrirLinConOrden(orden: String) {
        val abrir = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("orden_voz", orden)
        }
        startActivity(abrir)
    }

    private fun escucharEnSegundoPlano() {
        if (!activo || !SpeechRecognizer.isRecognitionAvailable(this)) return
        handler.post {
            try {
                recognizer?.destroy()
                recognizer = SpeechRecognizer.createSpeechRecognizer(this)
                val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                }
                recognizer?.setRecognitionListener(object : RecognitionListener {
                    override fun onPartialResults(partialResults: Bundle?) {
                        val parc = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.lowercase(Locale.ROOT) ?: ""
                        if (disparadores.any { parc.contains(it) }) {
                            recognizer?.stopListening()
                            abrirLinConOrden("")
                        }
                    }
                    override fun onResults(results: Bundle?) {
                        val texto = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.lowercase(Locale.ROOT) ?: ""
                        val match = disparadores.firstOrNull { texto.contains(it) }
                        if (match != null) {
                            val orden = texto.substringAfter(match).trim()
                            abrirLinConOrden(orden)
                        }
                        if (activo) handler.postDelayed({ escucharEnSegundoPlano() }, 300)
                    }
                    override fun onError(error: Int) {
                        if (activo) handler.postDelayed({ escucharEnSegundoPlano() }, 700)
                    }
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                recognizer?.startListening(i)
            } catch (e: Exception) {}
        }
    }

    override fun onDestroy() {
        activo = false
        recognizer?.destroy()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var webView: WebView
    private var tts: TextToSpeech? = null
    private var fileCallback: ValueCallback<Array<Uri>>? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)
        pedirPermisosNecesarios()

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#080a0f"))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.allowFileAccess = true
            settings.allowContentAccess = true

            addJavascriptInterface(PuenteNativoLin(), "LinNativa")

            webChromeClient = object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest) {
                    request.grant(request.resources)
                }
                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    fileCallback?.onReceiveValue(null)
                    fileCallback = filePathCallback
                    val i = Intent(Intent.ACTION_GET_CONTENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "image/*"
                    }
                    startActivityForResult(Intent.createChooser(i, "Elige avatar para LIN"), 303)
                    return true
                }
            }

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    procesarIntentAsistente(intent)
                }
            }
        }

        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")
    }

    private fun pedirPermisosNecesarios() {
        val permisos = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permisos.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val faltantes = permisos.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (faltantes.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, faltantes.toTypedArray(), 101)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        procesarIntentAsistente(intent)
    }

    private fun procesarIntentAsistente(i: Intent?) {
        if (i == null) return
        val orden = i.getStringExtra("orden_voz")
        if (orden != null) {
            i.removeExtra("orden_voz")
            if (orden.isNotBlank()) {
                enviarTexto(orden)
            } else {
                webView.evaluateJavascript("if(window.activarAuraAsistente) window.activarAuraAsistente(true);", null)
                lanzarReconocedorNativo()
            }
            return
        }
        if (i.action == Intent.ACTION_ASSIST || i.action == Intent.ACTION_VOICE_COMMAND) {
            i.action = null
            webView.evaluateJavascript("if(window.activarAuraAsistente) window.activarAuraAsistente(true);", null)
            lanzarReconocedorNativo()
        }
    }

    private fun lanzarReconocedorNativo() {
        tts?.stop()
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "LIN te escucha...")
            }
            startActivityForResult(intent, 202)
        } catch (e: Exception) {}
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("es", "MX")
        }
    }

    inner class PuenteNativoLin {
        @JavascriptInterface
        fun hablarNativo(texto: String, pitch: Float, rate: Float) {
            runOnUiThread {
                tts?.setPitch(pitch)
                tts?.setSpeechRate(rate)
                tts?.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "LIN_TTS")
            }
        }

        @JavascriptInterface
        fun escucharUnaVez() {
            runOnUiThread { lanzarReconocedorNativo() }
        }

        @JavascriptInterface
        fun toggleManosLibres(activar: Boolean) {
            runOnUiThread {
                val svc = Intent(this@MainActivity, LinEscuchaService::class.java)
                if (activar) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc)
                    else startService(svc)
                } else {
                    stopService(svc)
                }
            }
        }
    }

    private fun enviarTexto(texto: String) {
        val seguro = texto.replace(92.toChar().toString(), "").replace("'", " ").replace("\n", " ")
        webView.evaluateJavascript("if(window.recibirVozLin) window.recibirVozLin('$seguro');", null)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        webView.evaluateJavascript("if(window.setEstadoLin) window.setEstadoLin('Contigo • Eco Activo');", null)
        if (requestCode == 202 && resultCode == RESULT_OK) {
            val texto = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: ""
            if (texto.isNotBlank()) enviarTexto(texto)
        }
        if (requestCode == 303) {
            val res = if (resultCode == RESULT_OK && data?.data != null) arrayOf(data.data!!) else null
            fileCallback?.onReceiveValue(res)
            fileCallback = null
        }
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}
