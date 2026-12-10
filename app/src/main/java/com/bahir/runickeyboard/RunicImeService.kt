package com.bahir.runickeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class RunicImeService : InputMethodService() {
    private val runes = listOf(
        "ᚠ", "ᚢ", "ᚦ", "ᚨ", "ᚱ", "ᚲ",
        "ᚷ", "ᚹ", "ᚺ", "ᚾ", "ᛁ", "ᛃ",
        "ᛇ", "ᛈ", "ᛉ", "ᛊ", "ᛏ", "ᛒ",
        "ᛖ", "ᛗ", "ᛚ", "ᛜ", "ᛟ", "ᛞ"
    )
    private val keyColor = Color.rgb(60, 64, 67)
    private val accent = Color.rgb(174, 203, 250)
    private val textColor = Color.rgb(241, 243, 244)

    override fun onCreateInputView(): View {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 7, 5, 8)
            setBackgroundColor(Color.rgb(32, 33, 36))
        }
val numberRow = LinearLayout(this).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER
}

for (digit in listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")) {
    numberRow.addView(makeKey(digit, 20) {
        commit(digit)
    }, keyParams())
}

outer.addView(numberRow, LinearLayout.LayoutParams(-1, dp(42)))
val rowCounts = listOf(10, 9, 5)
var runeIndex = 0

for ((rowIndex, count) in rowCounts.withIndex()) {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
    }

    repeat(count) {
        val rune = runes[runeIndex++]

        val params = if (rowIndex == 2) {
            LinearLayout.LayoutParams(dp(46), dp(46)).apply {
                setMargins(dp(2), dp(2), dp(2), dp(3))
            }
        } else {
            keyParams()
        }

        row.addView(makeKey(rune, 29) {
            commit(rune)
        }, params)
    }

    if (rowIndex == 2) {
            row.addView(makeKey("⌫", 16) {
                currentInputConnection?.deleteSurroundingText(1, 0)
            }, keyParams())
        }
        outer.addView(row, LinearLayout.LayoutParams(-1, dp(51)))
}
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        controls.addView(makeKey("SPACE", 11) { commit(" ") }, controlParams(2.8f))
        controls.addView(makeKey("↵", 16) { performEnter() }, controlParams(1.2f))
        outer.addView(controls, LinearLayout.LayoutParams(-1, dp(48)))
        return outer
    }

    private fun playKeyFeedback() {
        val prefs = getSharedPreferences("runic_settings", Context.MODE_PRIVATE)

        if (prefs.getBoolean("sound_enabled", true)) {
            val volume = prefs.getInt("sound_volume", 60).coerceIn(0, 100)
            if (volume > 0) {
                val tone = ToneGenerator(AudioManager.STREAM_SYSTEM, volume)
                tone.startTone(ToneGenerator.TONE_PROP_CLICK, 35)
                Handler(Looper.getMainLooper()).postDelayed({
                    tone.release()
                }, 100)
            }
        }

        if (prefs.getBoolean("vibration_enabled", true)) {
            val strength = prefs.getInt("vibration_strength", 100).coerceIn(0, 255)
            if (strength > 0) {
                val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(20, strength))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(20)
                }
            }
        }
    }

    private fun makeKey(label: String, size: Int, action: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            textSize = size.toFloat()
            setTextColor(if (size == 29) textColor else accent)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                setColor(keyColor)
                cornerRadius = dp(7).toFloat()
                setStroke(dp(1), Color.rgb(80, 82, 85))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { playKeyFeedback(); action() }
            setPadding(1, 0, 1, 0)
        }

    private fun keyParams() = LinearLayout.LayoutParams(0, dp(46), 1f).apply {
        setMargins(dp(2), dp(2), dp(2), dp(3))
    }
    private fun controlParams(weight: Float) = LinearLayout.LayoutParams(0, dp(42), weight).apply {
        setMargins(dp(3), dp(2), dp(3), dp(2))
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun commit(s: String) { currentInputConnection?.commitText(s, 1) }
    private fun performEnter() {
        val ic = currentInputConnection ?: return
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
        if (action != null && action != EditorInfo.IME_ACTION_NONE &&
            action != EditorInfo.IME_ACTION_UNSPECIFIED) ic.performEditorAction(action)
        else ic.commitText("\n", 1)
    }
}
