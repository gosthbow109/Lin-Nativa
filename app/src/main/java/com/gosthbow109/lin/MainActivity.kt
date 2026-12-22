package com.gosthbow109.lin

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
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

            webViewClient = object : WebViewClient() {}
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
            runOnUiThread {
                tts?.stop()
                detenerMicrofono()
                try {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla con LIN...")
                    }
                    startActivityForResult(intent, 202)
                } catch (e: Exception) {
                    iniciarDictado(false)
                }
            }
        }

        @JavascriptInterface
        fun toggleManosLibres(activar: Boolean) {
            runOnUiThread {
                manosLibresOn = activar
                if (activar) iniciarDictado(true) else detenerMicrofono()
            }
        }
    }

    private fun detenerMicrofono() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
            speechRecognizer = null
        } catch (e: Exception) {
        }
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
                webView.evaluateJavascript("if(window.setEstadoLin) window.setEstadoLin('Escuchando...');", null)
            }
            override fun onResults(results: Bundle?) {
                val frase = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                webView.evaluateJavascript("if(window.setEstadoLin) window.setEstadoLin('Contigo • Eco Activo');", null)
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
                webView.evaluateJavascript("if(window.setEstadoLin) window.setEstadoLin('Contigo • Eco Activo');", null)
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
