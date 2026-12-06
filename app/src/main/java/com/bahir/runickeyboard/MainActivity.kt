package com.bahir.runickeyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(Color.rgb(24, 22, 20))
        }
        val title = TextView(this).apply {
            text = "ᚠ  RUNIC KEYBOARD  ᚠ"
            textSize = 27f
            setTextColor(Color.rgb(205, 169, 105))
            gravity = Gravity.CENTER
        }
        val desc = TextView(this).apply {
            text = "A standalone Elder Futhark keyboard\n24 runes • Works in any app"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 22, 0, 30)
        }
        val enable = Button(this).apply {
            text = "1. Enable Runic Keyboard"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        }
        val choose = Button(this).apply {
            text = "2. Choose Runic Keyboard"
            setOnClickListener {
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                    .showInputMethodPicker()
            }
        }
        layout.addView(title); layout.addView(desc); layout.addView(enable); layout.addView(choose)
        setContentView(layout)
    }
}
