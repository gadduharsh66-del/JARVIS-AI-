package com.jarvis.assistant

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.Manifest
import android.content.pm.PackageManager
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var speech: TextToSpeech
    private var recognizer: SpeechRecognizer? = null
    private lateinit var status: TextView
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        speech = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 40, 30, 40)
            setBackgroundColor(0xFF071426.toInt())
        }

        val title = TextView(this).apply {
            text = "J.A.R.V.I.S."
            textSize = 34f
            setTextColor(0xFF00D9FF.toInt())
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "SYSTEM ONLINE"
            textSize = 18f
            setTextColor(0xFF00FF99.toInt())
            gravity = Gravity.CENTER
        }

        result = TextView(this).apply {
            text = "Welcome, Sir."
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }

        val speakButton = Button(this).apply {
            text = "TALK TO JARVIS"
            setOnClickListener { startListening() }
        }

        val sleepButton = Button(this).apply {
            text = "SLEEP MODE"
            setOnClickListener {
                status.text = "SLEEP MODE"
                speech.stop()
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(result)
        layout.addView(speakButton)
        layout.addView(sleepButton)

        setContentView(layout)
    }

    override fun onInit(code: Int) {
        if (code == TextToSpeech.SUCCESS) {
            speech.language = Locale("en", "IN")
            speech.setSpeechRate(0.9f)
            speak("Hello Sir. JARVIS is online.")
        }
    }

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO), 100
            )
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech recognition unavailable", Toast.LENGTH_LONG).show()
            return
        }

        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)

        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                status.text = "LISTENING..."
            }

            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )
                val command = words?.firstOrNull() ?: ""
                result.text = command
                handleCommand(command.lowercase(Locale.ROOT))
                status.text = "SYSTEM ONLINE"
            }

            override fun onError(error: Int) {
                status.text = "TRY AGAIN"
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
        }

        recognizer?.startListening(intent)
    }

    private fun handleCommand(command: String) {
        when {
            command.contains("youtube") -> {
                openWebsite("https://www.youtube.com")
                speak("Opening YouTube")
            }
            command.contains("google") -> {
                openWebsite("https://www.google.com")
                speak("Opening Google")
            }
            command.contains("instagram") -> {
                openWebsite("https://www.instagram.com")
                speak("Opening Instagram")
            }
            command.contains("whatsapp") -> {
                openWebsite("https://www.whatsapp.com")
                speak("Opening WhatsApp")
            }
            else -> {
                speak("I heard you. AI brain will be connected in a later step.")
            }
        }
    }

    private fun openWebsite(url: String) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = android.net.Uri.parse(url)
        }
        startActivity(intent)
    }

    private fun speak(message: String) {
        if (::speech.isInitialized) {
            speech.speak(message, TextToSpeech.QUEUE_FLUSH, null, "JARVIS")
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        speech.stop()
        speech.shutdown()
        super.onDestroy()
    }
}
