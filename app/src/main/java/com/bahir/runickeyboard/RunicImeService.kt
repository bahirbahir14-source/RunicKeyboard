package com.bahir.runickeyboard

import android.inputmethodservice.InputMethodService
import android.graphics.Color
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
    private val keyColor = Color.rgb(57, 49, 40)
    private val accent = Color.rgb(210, 177, 116)
    private val textColor = Color.rgb(248, 240, 224)

    override fun onCreateInputView(): View {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 7, 5, 8)
            setBackgroundColor(Color.rgb(25, 23, 21))
        }
        val header = TextView(this).apply {
            text = "ᚠ   ELDER FUTHARK   ᚠ"
            textSize = 14f
            letterSpacing = 0.12f
            setTextColor(accent)
            gravity = Gravity.CENTER
            setPadding(0, 3, 0, 9)
        }
        outer.addView(header, LinearLayout.LayoutParams(-1, dp(30)))
        for (rowIndex in 0 until 4) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            for (col in 0 until 6) {
                val rune = runes[rowIndex * 6 + col]
                row.addView(makeKey(rune, 29) { commit(rune) }, keyParams())
            }
            outer.addView(row, LinearLayout.LayoutParams(-1, dp(51)))
        }
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        controls.addView(makeKey("⌫", 16) { currentInputConnection?.deleteSurroundingText(1, 0) }, controlParams(1.2f))
        controls.addView(makeKey("SPACE", 11) { commit(" ") }, controlParams(2.8f))
        controls.addView(makeKey("↵", 16) { performEnter() }, controlParams(1.2f))
        outer.addView(controls, LinearLayout.LayoutParams(-1, dp(48)))
        return outer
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
                setStroke(dp(1), Color.rgb(91, 75, 55))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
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
