package com.gosthbow109.lin

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.webkit.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var webView: WebView
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var escuchaActiva = true

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)
        pedirPermisosNativos()

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT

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

    private fun pedirPermisosNativos() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        } else {
            iniciarEscuchaEyLin()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            iniciarEscuchaEyLin()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("es", "MX")
            tts?.setSpeechRate(1.02f)
            tts?.setPitch(1.08f)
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
        fun detenerVoz() {
            runOnUiThread { tts?.stop() }
        }
    }

    private fun inyectarPuenteNativo() {
        val js = """
            window.hablar = function(texto) {
                if (typeof vozOn !== 'undefined' && !vozOn) return;
                const limpio = texto.replace(/<[^>]*>/g, '').replace(/[*#]/g, '').trim();
                if (!limpio) return;
                const p = parseFloat(mem?.pitch || 1.08);
                const r = parseFloat(mem?.rate || 1.02);
                if (window.LinNativa) window.LinNativa.hablarNativo(limpio.slice(0, 700), p, r);
            };
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }

    private fun iniciarEscuchaEyLin() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) return
        runOnUiThread {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onResults(results: Bundle?) {
                    val lista = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val frase = lista?.firstOrNull()?.lowercase(Locale.ROOT) ?: ""
                    if (frase.contains("ey lin") || frase.contains("oye lin") || frase.contains("hey lin")) {
                        val orden = frase.replace("ey lin", "").replace("oye lin", "").replace("hey lin", "").trim()
                        if (orden.isNotEmpty()) {
                            ejecutarComandoVoz(orden)
                        } else {
                            tts?.speak("Dime, te escucho.", TextToSpeech.QUEUE_FLUSH, null, "WAKE")
                        }
                    }
                    if (escuchaActiva) speechRecognizer?.startListening(intent)
                }
                override fun onError(error: Int) {
                    if (escuchaActiva) {
                        webView.postDelayed({ speechRecognizer?.startListening(intent) }, 900)
                    }
                }
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            speechRecognizer?.startListening(intent)
        }
    }

    private fun ejecutarComandoVoz(orden: String) {
        val limpio = orden.replace("'", "\\'")
        val js = "document.getElementById('txt').value = '$limpio'; enviar();"
        webView.evaluateJavascript(js, null)
    }

    override fun onResume() {
        super.onResume()
        escuchaActiva = true
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            iniciarEscuchaEyLin()
        }
    }

    override fun onPause() {
        super.onPause()
        escuchaActiva = false
        speechRecognizer?.stopListening()
    }

    override fun onDestroy() {
        tts?.shutdown()
        speechRecognizer?.destroy()
        super.onDestroy()
    }
}
