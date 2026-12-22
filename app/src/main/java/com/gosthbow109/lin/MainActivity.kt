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

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel("lin_voz", "LIN Escucha Activa", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(ch)
            val notif = Notification.Builder(this, "lin_voz")
                .setContentTitle("LIN te escucha")
                .setContentText("Di 'Ey Lin' para abrir")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .build()
            startForeground(1, notif)
        }
        activo = true
        escucharEnSegundoPlano()
        return START_STICKY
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
                }
                recognizer?.setRecognitionListener(object : RecognitionListener {
                    override fun onResults(results: Bundle?) {
                        val texto = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.lowercase(Locale.ROOT) ?: ""
                        if (texto.contains("ey lin") || texto.contains("oye lin") || texto.contains("hey lin") || texto.contains("elin")) {
                            val orden = texto.replace("ey lin", "").replace("oye lin", "").replace("hey lin", "").replace("elin", "").trim()
                            val abrir = Intent(this@LinEscuchaService, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                                putExtra("orden_voz", orden)
                            }
                            startActivity(abrir)
                        }
                        if (activo) handler.postDelayed({ escucharEnSegundoPlano() }, 400)
                    }
                    override fun onError(error: Int) {
                        if (activo) handler.postDelayed({ escucharEnSegundoPlano() }, 800)
                    }
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {}
                    override fun onPartialResults(partialResults: Bundle?) {}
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

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        }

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

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        procesarIntentAsistente(intent)
    }

    private fun procesarIntentAsistente(i: Intent?) {
        if (i == null) return
        val orden = i.getStringExtra("orden_voz")
        if (!orden.isNullOrBlank()) {
            i.removeExtra("orden_voz")
            enviarTexto(orden)
            return
        }
        if (i.action == Intent.ACTION_ASSIST || i.action == Intent.ACTION_VOICE_COMMAND || i.hasExtra("orden_voz")) {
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
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}
