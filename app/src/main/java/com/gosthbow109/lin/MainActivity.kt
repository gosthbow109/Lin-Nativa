package com.gosthbow109.lin

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.service.voice.VoiceInteractionService
import android.service.voice.VoiceInteractionSession
import android.service.voice.VoiceInteractionSessionService
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.*
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class LinVoiceService : VoiceInteractionService()

class LinSessionService : VoiceInteractionSessionService() {
    override fun onNewSession(args: Bundle?): VoiceInteractionSession = LinSession(this)
}

class LinSession(context: Context) : VoiceInteractionSession(context) {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreateContentView(): View {
        val contenedor = FrameLayout(context).apply {
            setBackgroundColor(Color.parseColor("#CC05080D"))
            setPadding(24, 180, 24, 24)
            setOnClickListener { hide() }
        }
        val web = WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.allowFileAccess = true
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (context.resources.displayMetrics.heightPixels * 0.62).toInt(),
                Gravity.BOTTOM
            )
            loadUrl("file:///android_asset/index.html")
        }
        contenedor.addView(web)
        return contenedor
    }
}

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var webView: WebView
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var manosLibresOn = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        }

        webView = WebView(this).apply {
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
                    inyectarPuenteNativo()
                }
            }
        }

        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")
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
                detenerMicrofono()
                tts?.setPitch(pitch)
                tts?.setSpeechRate(rate)
                tts?.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "LIN_TTS")
            }
        }

        @JavascriptInterface
        fun escucharUnaVez() {
            runOnUiThread { iniciarDictado(false) }
        }

        @JavascriptInterface
        fun toggleManosLibres(activar: Boolean) {
            runOnUiThread {
                manosLibresOn = activar
                if (activar) iniciarDictado(true) else detenerMicrofono()
            }
        }
    }

    private fun inyectarPuenteNativo() {
        val js = """
            window.hablar = function(texto) {
                if (typeof vozOn !== 'undefined' && !vozOn) return;
                const limpio = texto.replace(/<[^>]*>/g, '').replace(/[*#]/g, '').trim();
                if (!limpio) return;
                const p = parseFloat((typeof mem !== 'undefined' && mem.pitch) ? mem.pitch : 1.08);
                const r = parseFloat((typeof mem !== 'undefined' && mem.rate) ? mem.rate : 1.02);
                if (window.LinNativa) window.LinNativa.hablarNativo(limpio.slice(0, 700), p, r);
            };
            window.dictar = function() {
                if (window.LinNativa) window.LinNativa.escucharUnaVez();
            };
            if (!document.getElementById('btnEyLin')) {
                const b = document.createElement('button');
                b.id = 'btnEyLin';
                b.className = 'icon-btn off';
                b.textContent = 'Ey Lin: OFF';
                let on = false;
                b.onclick = () => {
                    on = !on;
                    b.textContent = on ? 'Ey Lin: ON' : 'Ey Lin: OFF';
                    b.className = on ? 'icon-btn on' : 'icon-btn off';
                    if (window.LinNativa) window.LinNativa.toggleManosLibres(on);
                };
                document.getElementById('btnVoz')?.parentElement?.prepend(b);
            }
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }

    private fun detenerMicrofono() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
            speechRecognizer = null
        } catch (e: Exception) {}
    }

    private fun iniciarDictado(continuo: Boolean) {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) return
        tts?.stop()
        detenerMicrofono()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
        }
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                webView.evaluateJavascript("document.getElementById('estado').textContent='Escuchando...';", null)
            }
            override fun onResults(results: Bundle?) {
                val frase = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                webView.evaluateJavascript("document.getElementById('estado').textContent='Contigo • Eco Activo';", null)
                if (continuo) {
                    val baja = frase.lowercase(Locale.ROOT)
                    if (baja.contains("ey lin") || baja.contains("oye lin") || baja.contains("hey lin")) {
                        val orden = baja.replace("ey lin", "").replace("oye lin", "").replace("hey lin", "").trim()
                        if (orden.isNotEmpty()) enviarTexto(orden)
                        else tts?.speak("Dime, te escucho.", TextToSpeech.QUEUE_FLUSH, null, "WAKE")
                    }
                    if (manosLibresOn) iniciarDictado(true) else detenerMicrofono()
                } else {
                    detenerMicrofono()
                    if (frase.isNotBlank()) enviarTexto(frase)
                }
            }
            override fun onError(error: Int) {
                webView.evaluateJavascript("document.getElementById('estado').textContent='Contigo • Eco Activo';", null)
                if (continuo && manosLibresOn) {
                    webView.postDelayed({ iniciarDictado(true) }, 800)
                } else {
                    detenerMicrofono()
                }
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        speechRecognizer?.startListening(intent)
    }

    private fun enviarTexto(texto: String) {
        val seguro = texto.replace("\\", "\\\\").replace("'", "\\'").replace("\n", " ")
        webView.evaluateJavascript("document.getElementById('txt').value='$seguro'; if(typeof enviar==='function') enviar();", null)
    }

    override fun onPause() {
        super.onPause()
        detenerMicrofono()
    }

    override fun onDestroy() {
        tts?.shutdown()
        detenerMicrofono()
        super.onDestroy()
    }
}
