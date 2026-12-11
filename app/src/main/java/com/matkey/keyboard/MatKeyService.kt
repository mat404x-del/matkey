package com.matkey.keyboard

import android.inputmethodservice.InputMethodService
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.BitmapFactory
import android.net.Uri
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*
import android.text.TextUtils

class MatKeyService : InputMethodService() {
    private val p by lazy { getSharedPreferences("matkey", Context.MODE_PRIVATE) }
    private var lang = "fa"
    private var emojiMode = false
    private var symbolMode = false
    private var shift = false
    private var root: LinearLayout? = null

    override fun onCreateInputView(): View {
        lang = p.getString("language", "fa") ?: "fa"
        return buildKeyboard()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (info != null && p.getBoolean("autoCaps", true) &&
            (info.inputType and android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES) != 0) shift = true
        refresh()
    }

    private fun buildKeyboard(): View {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), dp(6), dp(5), dp(7))
            background = GradientDrawable().apply {
                setColor(themeBg()); cornerRadius = dp(18).toFloat()
            }
        }
        root = outer
        applyCustomBackground(outer)
        val oneHand = p.getString("oneHand", "off")
        outer.gravity = when (oneHand) {
            "right" -> Gravity.END
            "left" -> Gravity.START
            else -> Gravity.CENTER
        }
        if (p.getBoolean("toolbar", true)) {
            val bar = LinearLayout(this).apply { gravity = Gravity.CENTER; orientation = LinearLayout.HORIZONTAL }
            tool(bar, "☰") { emojiMode = false; symbolMode = false; refresh() }
            tool(bar, "😊") { if (p.getBoolean("emoji", true)) { emojiMode = !emojiMode; symbolMode = false; refresh() } }
            tool(bar, "🌐") { lang = if (lang == "fa") "en" else "fa"; emojiMode = false; refresh() }
            tool(bar, "⚙") { try { startActivity(Intent(this, SettingsActivity::class.java).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {} }
            tool(bar, "⌄") { requestHideSelf(0) }
            outer.addView(bar, LinearLayout.LayoutParams(-1, dp(38)))
        }
        if (emojiMode) {
            val emojis = "😀 😃 😄 😁 😆 😅 😂 🙂 🙃 😉 😊 😍 🥰 😎 🤩 😭 😡 👍 👎 👏 🙏 ❤️ 💙 🔥 ✨ 🎉".split(" ")
            for (chunk in emojis.chunked(7)) {
                val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
                chunk.forEach { e -> key(row, e, 1f) { commit(e) } }
                outer.addView(row, rowParams())
            }
            val bottom = LinearLayout(this)
            key(bottom, "ABC", 1f) { emojiMode = false; refresh() }
            key(bottom, "⌫", 1f) { delete() }
            outer.addView(bottom, rowParams())
            return outer
        }

        val rows = if (lang == "fa") {
            listOf(
                "ض ص ث ق ف غ ع ه خ ح ج چ",
                "ش س ی ب ل ا ت ن م ک گ",
                "ظ ط ز ر ذ د پ و ژ"
            )
        } else {
            listOf(
                if (shift) "Q W E R T Y U I O P" else "q w e r t y u i o p",
                if (shift) "A S D F G H J K L" else "a s d f g h j k l",
                if (shift) "Z X C V B N M" else "z x c v b n m"
            )
        }
        if (p.getBoolean("numberRow", true)) addTextRow(outer, "1 2 3 4 5 6 7 8 9 0".split(" "))
        if (symbolMode) {
            addTextRow(outer, listOf("1","2","3","4","5","6","7","8","9","0"))
            addTextRow(outer, listOf("@","#","$","%","&","-","+","(",")","/"))
            addTextRow(outer, listOf("*","\\\"","' ",":",";","!","?"))
        } else rows.forEachIndexed { index, text ->
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
            if (index == 2) key(row, "⇧", 1.25f) { shift = !shift; refresh() }
            text.split(" ").forEach { ch ->
                key(row, ch, 1f) { commit(if (shift && lang == "en") ch.uppercase() else ch); if (shift) { shift = false; refresh() } }
            }
            if (index == 2) key(row, "⌫", 1.25f) { delete() }
            outer.addView(row, rowParams())
        }

        val controls = LinearLayout(this).apply { gravity = Gravity.CENTER }
        key(controls, "?123", 1.35f) { symbolMode = !symbolMode; refresh() }
        key(controls, ",", .7f) { commit(",") }
        key(controls, if (lang == "fa") "فارسی" else "English", 1.2f) { lang = if (lang == "fa") "en" else "fa"; refresh() }
        key(controls, "space", 3.4f) { commit(" ") }
        key(controls, ".", .7f) { commit(".") }
        key(controls, "↵", 1.2f) { enter() }
        outer.addView(controls, rowParams())
        return outer
    }

    private fun addTextRow(parent: LinearLayout, chars: List<String>) {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
        chars.forEach { ch -> key(row, ch, 1f) { commit(ch) } }
        parent.addView(row, rowParams())
    }

    private fun tool(parent: LinearLayout, label: String, action: () -> Unit) {
        val b = TextView(this).apply {
            text = label; textSize = 18f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            setOnClickListener { action() }
        }
        parent.addView(b, LinearLayout.LayoutParams(0, -1, 1f))
    }

    private fun key(parent: LinearLayout, label: String, weight: Float, action: () -> Unit) {
        val tv = TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = if (label.length > 3) 12f else 18f
            setTextColor(labelColor())
            typeface = selectedTypeface()
            val radius = (p.getString("radius", "14")?.toIntOrNull() ?: 14)
            background = GradientDrawable().apply {
                setColor(keyColor())
                cornerRadius = dp(radius).toFloat()
                val border = p.getString("border", "1")?.toIntOrNull() ?: 1
                if (border > 0) setStroke(dp(border), Color.argb(65, 255, 255, 255))
            }
            setOnClickListener { feedback(); action() }
            if (p.getBoolean("longPress", true)) setOnLongClickListener {
                if (label == "space") { lang = if (lang == "fa") "en" else "fa"; refresh() }
                else if (label == "⌫") { currentInputConnection?.deleteSurroundingText(1, 0) }
                else if (label.length == 1) commit(when(label) { "a" -> "@"; "e" -> "€"; "s" -> "$"; else -> label }) 
                true
            }
        }
        val compact = p.getBoolean("compact", false)
        val baseSize = when (p.getString("keySize", "normal")) { "small" -> 40; "large" -> 54; else -> 47 }
        val size = if (compact) (baseSize * 0.84f).toInt() else baseSize
        val margin = if (compact) 1 else 2
        val lp = LinearLayout.LayoutParams(0, dp(size), weight).apply {
            setMargins(dp(margin), dp(if (compact) 1 else 3), dp(margin), dp(if (compact) 1 else 3))
        }
        parent.addView(tv, lp)
    }

    private fun rowParams() = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(1) }
    private fun commit(s: String) { currentInputConnection?.commitText(s, 1) }
    private fun delete() {
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!TextUtils.isEmpty(selected)) ic.commitText("", 1) else ic.deleteSurroundingText(1, 0)
    }
    private fun enter() {
        val ic = currentInputConnection ?: return
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) ic.performEditorAction(action)
        else ic.commitText("\\n", 1)
    }
    private fun feedback() {
        if (p.getBoolean("sound", false)) {
            val vol = p.getString("soundVolume", "0.55")?.toFloatOrNull() ?: .55f
            val fx = when (p.getString("soundType", "click")) { "soft" -> AudioManager.FX_KEYPRESS_SPACEBAR; "tick" -> AudioManager.FX_KEYPRESS_DELETE; else -> AudioManager.FX_KEYPRESS_STANDARD }
            try { (getSystemService(AUDIO_SERVICE) as AudioManager).playSoundEffect(fx, vol) } catch (_: Exception) {}
        }
        if (p.getBoolean("haptic", true)) {
            val ms = p.getString("vibration", "10")?.toLongOrNull() ?: 10L
            try {
                val v = getSystemService(VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= 26) {
                    v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(ms)
                }
            } catch (_: Exception) {}
        }
    }
    private fun applyCustomBackground(target: LinearLayout) {
        val raw = p.getString("backgroundUri", null) ?: return
        try {
            val uri = Uri.parse(raw)
            val bitmap = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return
            val drawable = BitmapDrawable(resources, bitmap)
            drawable.alpha = 150
            target.background = drawable
        } catch (_: Exception) {
            p.edit().remove("backgroundUri").apply()
        }
    }

    private fun selectedTypeface(): Typeface = when (p.getString("font", "default")) {
        "sans" -> Typeface.SANS_SERIF
        "serif" -> Typeface.SERIF
        "mono" -> Typeface.MONOSPACE
        "rounded" -> Typeface.create("sans-serif-rounded", Typeface.NORMAL)
        else -> Typeface.DEFAULT
    }
    private fun labelColor() = when (p.getString("labelColor", "white")) {
        "black" -> Color.BLACK; "gold" -> Color.rgb(255, 210, 125); "ice" -> Color.rgb(190, 235, 255); else -> Color.WHITE
    }
    private fun themeBg() = when (p.getString("theme", "midnight")) {
        "ocean" -> Color.rgb(8, 39, 61); "lavender" -> Color.rgb(42, 34, 65)
        "forest" -> Color.rgb(19, 49, 39); "sunset" -> Color.rgb(69, 35, 39)
        "rose" -> Color.rgb(58, 31, 48); "light" -> Color.rgb(224, 228, 238)
        else -> Color.rgb(13, 16, 29)
    }
    private fun keyColor() = Color.argb(
        p.getString("keyAlpha", "205")?.toIntOrNull() ?: 205,
        when (p.getString("theme", "midnight")) {
            "ocean" -> 27; "lavender" -> 73; "forest" -> 35; "sunset" -> 91; "rose" -> 94; "light" -> 255; else -> 38
        },
        when (p.getString("theme", "midnight")) {
            "ocean" -> 73; "lavender" -> 61; "forest" -> 77; "sunset" -> 53; "rose" -> 48; "light" -> 255; else -> 43
        },
        when (p.getString("theme", "midnight")) {
            "ocean" -> 98; "lavender" -> 103; "forest" -> 58; "sunset" -> 62; "rose" -> 72; "light" -> 255; else -> 66
        })
    private fun refresh() { try { setInputView(buildKeyboard()) } catch (_: Exception) {} }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onEvaluateFullscreenMode(): Boolean = false
}
