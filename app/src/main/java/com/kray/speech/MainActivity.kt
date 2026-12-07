package com.kray.speech

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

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
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val subtitle = TextView(this).apply {
            text = "ТВОЙ ГОЛОС — ТВОЙ ТЕКСТ"
            textSize = 13f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }

        val description = TextView(this).apply {
            text = "Распознавание речи"
            textSize = 21f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 55, 0, 20)
        }

        val microphone = Button(this).apply {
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

        val result = EditText(this).apply {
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
                val clipboard = getSystemService(CLIPBOARD_SERVICE)
                    as android.content.ClipboardManager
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
}
