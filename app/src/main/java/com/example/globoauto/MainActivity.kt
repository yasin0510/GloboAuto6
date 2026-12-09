package com.example.globoauto

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("bot", MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
        }

        val title = TextView(this).apply {
            text = "Globo Auto"
            textSize = 26f
        }

        val accessibilityButton = Button(this).apply {
            text = "فعال‌سازی دسترسی"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            }
        }

        val startButton = Button(this).apply {
            text = "شروع ربات"
            setOnClickListener {
                prefs.edit().putBoolean("running", true).apply()
            }
        }

        val stopButton = Button(this).apply {
            text = "توقف ربات"
            setOnClickListener {
                prefs.edit().putBoolean("running", false).apply()
            }
        }

        layout.addView(title)
        layout.addView(accessibilityButton)
        layout.addView(startButton)
        layout.addView(stopButton)

        setContentView(layout)
    }
}
