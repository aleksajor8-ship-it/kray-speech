package com.kray.speech

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private var recognizer: SpeechRecognizer? = null
    private lateinit var microphone: Button
    private lateinit var result: EditText
    private lateinit var description: TextView
    private var listening = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 35, 24, 24)
            setBackgroundColor(Color.rgb(248, 250, 255))
        }

        val title = TextView(this).apply {
            text = "KRAY SPEECH"
            textSize = 28f
            setTextColor(Color.rgb(35, 75, 170))
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "ТВОЙ ГОЛОС — ТВОЙ ТЕКСТ"
            textSize = 13f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }

        description = TextView(this).apply {
            text = "Распознавание русской речи"
            textSize = 18f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 55, 0, 20)
        }

        microphone = Button(this).apply {
            text = "🎙 НАЧАТЬ ДИКТОВКУ"
            textSize = 17f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(48, 105, 220))
        }

        val resultTitle = TextView(this).apply {
            text = "Распознанный текст"
            textSize = 17f
            setTextColor(Color.DKGRAY)
            setPadding(0, 35, 0, 12)
        }

        result = EditText(this).apply {
            hint = "Здесь появится твой текст..."
            textSize = 16f
            gravity = Gravity.TOP
            minLines = 6
            setPadding(16, 16, 16, 16)
            setBackgroundColor(Color.WHITE)
        }

        val copy = Button(this).apply {
            text = "КОПИРОВАТЬ ТЕКСТ"
            setOnClickListener {
                val clipboard =
                    getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                val clip = android.content.ClipData.newPlainText(
                    "KRAY SPEECH", result.text
                )
                clipboard.setPrimaryClip(clip)
                Toast.makeText(
                    this@MainActivity,
                    "Текст скопирован",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        microphone.setOnClickListener {
            if (listening) {
                recognizer?.stopListening()
            } else {
                checkPermissionAndStart()
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(description)
        root.addView(microphone)
        root.addView(resultTitle)
        root.addView(result, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))
        root.addView(copy)

        setContentView(root)
    }

    private fun checkPermissionAndStart() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO), 100
            )
            return
        }
        startListening()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )
        if (requestCode == 100 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening()
        } else {
            description.text = "Необходимо разрешение на микрофон"
        }
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            description.text = "Распознавание речи недоступно на устройстве"
            return
        }

        try {
            if (recognizer == null) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(this)
                recognizer?.setRecognitionListener(
                    object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            description.text = "Слушаю тебя..."
                        }

                        override fun onBeginningOfSpeech() {
                            description.text = "Речь обнаружена..."
                        }

                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {
                            description.text = "Обрабатываю речь..."
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}

                        override fun onPartialResults(partialResults: Bundle?) {}

                        override fun onResults(results: Bundle?) {
                            val texts = results?.getStringArrayList(
                                SpeechRecognizer.RESULTS_RECOGNITION
                            )
                            if (!texts.isNullOrEmpty()) {
                                val oldText = result.text.toString()
                                result.setText(
                                    if (oldText.isBlank()) texts[0]
                                    else "$oldText ${texts[0]}"
                                )
                            }
                            listening = false
                            microphone.text = "🎙 НАЧАТЬ ДИКТОВКУ"
                            description.text = "Распознавание завершено"
                        }

                        override fun onError(error: Int) {
                            listening = false
                            microphone.text = "🎙 НАЧАТЬ ДИКТОВКУ"
                            description.text = when (error) {
                                SpeechRecognizer.ERROR_NO_MATCH ->
                                    "Речь не распознана. Попробуй ещё раз"
                                SpeechRecognizer.ERROR_NETWORK ->
                                    "Проверь подключение к интернету"
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                                    "Нет доступа к микрофону"
                                SpeechRecognizer.ERROR_AUDIO ->
                                    "Ошибка микрофона"
                                else -> "Ошибка распознавания: $error"
                            }
                        }
                    }
                )
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ru-RU")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }

            listening = true
            microphone.text = "ОСТАНОВИТЬ"
            description.text = "Запускаю микрофон..."
            recognizer?.startListening(intent)

        } catch (e: Exception) {
            listening = false
            microphone.text = "🎙 НАЧАТЬ ДИКТОВКУ"
            description.text = "Ошибка запуска: ${e.message}"
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        recognizer = null
        super.onDestroy()
    }
}
