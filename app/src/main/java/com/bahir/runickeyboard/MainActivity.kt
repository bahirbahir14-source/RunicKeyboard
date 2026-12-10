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
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("runic_settings", Context.MODE_PRIVATE)
    }

    private val bg = Color.rgb(24, 25, 28)
    private val accent = Color.rgb(174, 203, 250)
    private val white = Color.rgb(241, 243, 244)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun baseLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 28, 24, 28)
            setBackgroundColor(bg)
        }
    }

    private fun addTitle(layout: LinearLayout, text: String) {
        layout.addView(TextView(this).apply {
            this.text = text
            textSize = 25f
            setTextColor(accent)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 24)
        })
    }

    private fun addButton(layout: LinearLayout, text: String, action: () -> Unit) {
        layout.addView(Button(this).apply {
            this.text = text
            setOnClickListener { action() }
        })
    }

    private fun showHome() {
        val layout = baseLayout()
        addTitle(layout, "ᚠ RUNIC KEYBOARD ᚠ")

        layout.addView(TextView(this).apply {
            text = "A standalone Elder Futhark keyboard\n24 runes • Works in any app"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 24)
        })

        addButton(layout, "1. Enable Runic Keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        addButton(layout, "2. Choose Runic Keyboard") {
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                .showInputMethodPicker()
        }

        addButton(layout, "3. Keyboard Settings") {
            showSettings()
        }

        setContentView(layout)
    }

    private fun showSettings() {
        val layout = baseLayout()
        addTitle(layout, "Keyboard Settings")

        val soundSwitch = Switch(this).apply {
            text = "Typing sound"
            textSize = 17f
            setTextColor(white)
            isChecked = prefs.getBoolean("sound_enabled", true)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean("sound_enabled", checked).apply()
            }
        }
        layout.addView(soundSwitch)

        addSlider(
            layout,
            "Sound volume",
            "sound_volume",
            60,
            100
        )

        val vibrationSwitch = Switch(this).apply {
            text = "Vibration"
            textSize = 17f
            setTextColor(white)
            isChecked = prefs.getBoolean("vibration_enabled", true)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean("vibration_enabled", checked).apply()
            }
        }
        layout.addView(vibrationSwitch)

        addSlider(
            layout,
            "Vibration strength",
            "vibration_strength",
            100,
            255
        )

        addButton(layout, "Back") {
            showHome()
        }

        setContentView(layout)
    }

    private fun addSlider(
        layout: LinearLayout,
        label: String,
        key: String,
        defaultValue: Int,
        maxValue: Int
    ) {
        val value = TextView(this).apply {
            setTextColor(white)
            textSize = 16f
            setPadding(0, 18, 0, 4)
        }
        layout.addView(value)

        val seek = SeekBar(this).apply {
            max = maxValue
            progress = prefs.getInt(key, defaultValue)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    bar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    value.text = "$label: $progress"
                    if (fromUser) {
                        prefs.edit().putInt(key, progress).apply()
                    }
                }

                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
        }
        value.text = "$label: ${seek.progress}"
        layout.addView(seek)
    }
}
