package com.myanmar.keyboard

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.inputmethodservice.InputMethodService
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Vibrator
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.TextUtils
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MyanmarKeyboardService : InputMethodService() {

    enum class KeyboardTheme { CLASSIC_DARK, MYANMAR_GOLD, THAI_BLUE }
    enum class Mode { LETTERS, NUMBERS, SYMBOLS, EMOJI }
    enum class InputLang { MYANMAR, THAI, ENGLISH }

    private data class ThemePalette(
        val keyboardBg: Int,
        val keyNormal: Int,
        val keyNormalPressed: Int,
        val keySpecial: Int,
        val keySpecialPressed: Int,
        val keyText: Int,
        val keySpecialText: Int,
        val strokeColor: Int
    )

    companion object {
        var instance: MyanmarKeyboardService? = null
        var voiceLanguage = "my-MM"
        var translateTarget = "th"
        var currentTheme: KeyboardTheme = KeyboardTheme.CLASSIC_DARK
        var eVowelMode = "STANDARD"

        private val CONSONANT_REGEX = Regex("[က-အ]")
        private val MEDIAL_REGEX = Regex("[ျြွှ]")
        private val VOWEL_REGEX = Regex("[ါာိီုူဲောော်ိုံ]")

        fun applyTheme(theme: KeyboardTheme) {
            currentTheme = theme
            instance?.refresh()
        }

        fun refreshExternal() {
            instance?.refresh()
        }

        fun setDefaultInputLanguage(langName: String) {
            val lang = when (langName) {
                "THAI" -> InputLang.THAI
                "ENGLISH" -> InputLang.ENGLISH
                else -> InputLang.MYANMAR
            }
            instance?.applyInputLanguage(lang)
        }
    }

    private var mode = Mode.LETTERS
    private var currentLang = InputLang.MYANMAR
    private var isShift = false
    private var isListening = false
    private var pendingEVowel = false
    private var speechRecognizer: SpeechRecognizer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var isDeletingHeld = false

    private val repeatDeleteRunnable = object : Runnable {
        override fun run() {
            if (!isDeletingHeld) return
            currentInputConnection?.deleteSurroundingText(1, 0)
            mainHandler.postDelayed(this, 65)
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    override fun onCreateInputView(): View = buildKeyboard()

    private fun refresh() {
        setInputView(buildKeyboard())
    }

    private fun applyInputLanguage(lang: InputLang) {
        currentLang = lang
        isShift = false
        setLanguageDefaults()
        refresh()
    }

    private fun setLanguageDefaults() {
        when (currentLang) {
            InputLang.MYANMAR -> {
                voiceLanguage = "my-MM"
                translateTarget = "th"
            }
            InputLang.THAI -> {
                voiceLanguage = "th-TH"
                translateTarget = "my"
            }
            InputLang.ENGLISH -> {
                voiceLanguage = "en-US"
                translateTarget = "my"
            }
        }
    }

    private fun paletteFor(theme: KeyboardTheme): ThemePalette = when (theme) {
        KeyboardTheme.CLASSIC_DARK -> ThemePalette(
            Color.parseColor("#141821"), Color.parseColor("#252B38"),
            Color.parseColor("#3A4357"), Color.parseColor("#1D222D"),
            Color.parseColor("#2E3647"), Color.parseColor("#F5F7FA"),
            Color.parseColor("#93C5FD"), Color.parseColor("#2F3748")
        )
        KeyboardTheme.MYANMAR_GOLD -> ThemePalette(
            Color.parseColor("#1F1610"), Color.parseColor("#36261B"),
            Color.parseColor("#523928"), Color.parseColor("#2A1D14"),
            Color.parseColor("#422E20"), Color.parseColor("#FFF8EB"),
            Color.parseColor("#FBBF24"), Color.parseColor("#4A3425")
        )
        KeyboardTheme.THAI_BLUE -> ThemePalette(
            Color.parseColor("#0F1D2E"), Color.parseColor("#1C334F"),
            Color.parseColor("#2B4D75"), Color.parseColor("#15273D"),
            Color.parseColor("#223D5E"), Color.parseColor("#F0F9FF"),
            Color.parseColor("#67E8F9"), Color.parseColor("#274569")
        )
    }

    private fun createKeyDrawable(fill: Int, pressed: Int, stroke: Int): StateListDrawable {
        val density = resources.displayMetrics.density
        val radius = 6 * density
        val strokeWidth = (1 * density).toInt().coerceAtLeast(1)
        val normal = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(fill)
            setStroke(strokeWidth, stroke)
        }
        val down = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(pressed)
            setStroke(strokeWidth, stroke)
        }
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), down)
            addState(intArrayOf(), normal)
        }
    }

    private fun buildKeyboard(): View {
        val palette = paletteFor(currentTheme)
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(palette.keyboardBg)
            setPadding(0, 0, 0, (6 * resources.displayMetrics.density).toInt())
        }

        container.addView(buildRow(topToolbarRow(), palette, 42, 11.5f, true))

        when (mode) {
            Mode.LETTERS -> when (currentLang) {
                InputLang.MYANMAR -> {
                    container.addView(buildRow(if (isShift) MyanmarLayout.lettersRow1Shift else MyanmarLayout.lettersRow1, palette))
                    container.addView(buildRow(if (isShift) MyanmarLayout.lettersRow2Shift else MyanmarLayout.lettersRow2, palette))
                    container.addView(buildRow(if (isShift) MyanmarLayout.lettersRow3Shift else MyanmarLayout.lettersRow3, palette))
                    container.addView(buildRow(shiftRow(if (isShift) MyanmarLayout.lettersRow4Shift else MyanmarLayout.lettersRow4), palette))
                    container.addView(buildRow(bottomRow(), palette))
                }
                InputLang.THAI -> {
                    container.addView(buildRow(if (isShift) MyanmarLayout.thaiRow1Shift else MyanmarLayout.thaiNumbersRow1, palette))
                    container.addView(buildRow(if (isShift) MyanmarLayout.thaiRow2Shift else MyanmarLayout.thaiRow1, palette))
                    container.addView(buildRow(if (isShift) MyanmarLayout.thaiRow3Shift else MyanmarLayout.thaiRow2, palette))
                    container.addView(buildRow(shiftRow(if (isShift) MyanmarLayout.thaiRow4Shift else MyanmarLayout.thaiRow3), palette))
                    container.addView(buildRow(bottomRow(), palette))
                }
                InputLang.ENGLISH -> {
                    container.addView(buildRow(MyanmarLayout.englishNumbersRow1, palette))
                    container.addView(buildRow(MyanmarLayout.englishRow1, palette))
                    container.addView(buildRow(MyanmarLayout.englishRow2, palette))
                    container.addView(buildRow(shiftRow(MyanmarLayout.englishRow3), palette))
                    container.addView(buildRow(bottomRow(), palette))
                }
            }
            Mode.NUMBERS -> {
                container.addView(buildRow(MyanmarLayout.numbersRow1, palette))
                container.addView(buildRow(MyanmarLayout.numbersRow2, palette))
                container.addView(buildRow(symbolSwitchRow(true), palette))
                container.addView(buildRow(bottomRow(), palette))
            }
            Mode.SYMBOLS -> {
                container.addView(buildRow(MyanmarLayout.symbolsRow1, palette))
                container.addView(buildRow(MyanmarLayout.symbolsRow2, palette))
                container.addView(buildRow(symbolSwitchRow(false), palette))
                container.addView(buildRow(bottomRow(), palette))
            }
            Mode.EMOJI -> {
                container.addView(buildRow(MyanmarLayout.emojiRow1, palette))
                container.addView(buildRow(MyanmarLayout.emojiRow2, palette))
                container.addView(buildRow(MyanmarLayout.emojiRow3, palette))
                container.addView(buildRow(MyanmarLayout.emojiRow4, palette))
                container.addView(buildRow(listOf(
                    KeyModel("ABC", action = KeyAction.SWITCH_TO_LETTERS, flexWeight = 2f),
                    KeyModel("⌫", action = KeyAction.BACKSPACE, flexWeight = 1.5f)
                ), palette))
            }
        }
        return container
    }

    private fun topToolbarRow(): List<KeyModel> {
        val thai = voiceLanguage.startsWith("th", true)
        val english = voiceLanguage.startsWith("en", true)
        if (isListening) {
            return listOf(
                KeyModel(if (thai) "⏹ หยุด" else if (english) "⏹ Stop" else "⏹ ရပ်မည်",
                    action = KeyAction.VOICE, flexWeight = 1.5f),
                KeyModel(if (thai) "➤ ส่ง" else if (english) "➤ Send" else "➤ ပို့မည်",
                    action = KeyAction.SEND, flexWeight = 1.5f)
            )
        }
        val kb = if (thai) "🌐 แป้น" else if (english) "🌐 KB" else "🌐 ကီးဘုတ်"
        val voice = if (thai) "🎙️ 🇹🇭 ไทย" else if (english) "🎙️ 🇺🇸 Eng" else "🎙️ 🇲🇲 မြန်မာ"
        val trans = if (thai) {
            when (translateTarget) { "my" -> "🌍 แปลพม่า"; "en" -> "🌍 แปล Eng"; else -> "🌍 แปลไทย" }
        } else if (english) {
            when (translateTarget) { "th" -> "🌍 To Thai"; "my" -> "🌍 To MM"; else -> "🌍 To EN" }
        } else {
            when (translateTarget) { "th" -> "🌍 ထိုင်းပြန်"; "en" -> "🌍 Engပြန်"; else -> "🌍 မြန်မာပြန်" }
        }
        return listOf(
            KeyModel(kb, action = KeyAction.SWITCH_KEYBOARD, flexWeight = 1.1f),
            KeyModel(voice, action = KeyAction.VOICE, flexWeight = 1.25f),
            KeyModel(trans, action = KeyAction.TRANSLATE, flexWeight = 1.25f),
            KeyModel(if (thai) "😊 อิโมจิ" else "😊 Emoji", action = KeyAction.SWITCH_TO_EMOJI, flexWeight = 1.1f)
        )
    }

    private fun shiftRow(row: List<KeyModel>): List<KeyModel> =
        listOf(KeyModel(if (isShift) "⬆" else "⇧", action = KeyAction.SHIFT, flexWeight = 1.5f)) +
            row + listOf(KeyModel("⌫", action = KeyAction.BACKSPACE, flexWeight = 1.5f))

    private fun symbolSwitchRow(toSymbols: Boolean): List<KeyModel> {
        val switch = if (toSymbols) KeyModel("#+=", action = KeyAction.SWITCH_TO_SYMBOLS, flexWeight = 1.5f)
        else KeyModel("123", action = KeyAction.SWITCH_TO_NUMBERS, flexWeight = 1.5f)
        val middle = if (toSymbols) MyanmarLayout.symbolsRow3 else MyanmarLayout.numbersRow3
        return listOf(switch) + middle + listOf(KeyModel("⌫", action = KeyAction.BACKSPACE, flexWeight = 1.5f))
    }

    private fun langKey() = KeyModel(
        label = when (currentLang) {
            InputLang.MYANMAR -> "ไทย"
            InputLang.THAI -> "EN"
            InputLang.ENGLISH -> "မြန်"
        },
        action = KeyAction.SWITCH_LANGUAGE,
        flexWeight = 1.3f
    )

    private fun cycleInputLanguage() {
        currentLang = when (currentLang) {
            InputLang.MYANMAR -> InputLang.THAI
            InputLang.THAI -> InputLang.ENGLISH
            InputLang.ENGLISH -> InputLang.MYANMAR
        }
        isShift = false
        setLanguageDefaults()
        refresh()
    }

    private fun bottomRow(): List<KeyModel> {
        val number = if (mode == Mode.LETTERS)
            KeyModel("123", action = KeyAction.SWITCH_TO_NUMBERS, flexWeight = 1.4f)
        else KeyModel("ABC", action = KeyAction.SWITCH_TO_LETTERS, flexWeight = 1.4f)
        val keys = mutableListOf(number)
        if (mode == Mode.LETTERS) keys.add(langKey())
        keys.add(KeyModel(",", output = ",", flexWeight = 0.9f))
        keys.add(KeyModel("Space", output = " ", action = KeyAction.SPACE, flexWeight = 4.5f))
        keys.add(KeyModel(".", output = ".", flexWeight = 0.9f))
        keys.add(KeyModel("⏎", action = KeyAction.ENTER, flexWeight = 1.5f))
        return keys
    }

    private fun buildRow(
        keys: List<KeyModel>,
        palette: ThemePalette,
        customHeightDp: Int = 46,
        customTextSize: Float? = null,
        isToolbar: Boolean = false
    ): LinearLayout {
        val density = resources.displayMetrics.density
        val rowPad = (3 * density).toInt()
        val keyHeight = (customHeightDp * density).toInt()
        val margin = (1 * density).toInt()
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(rowPad, rowPad, rowPad, 0)
        }

        keys.forEach { key ->
            val special = key.action != KeyAction.NONE
            val btn = Button(this).apply {
                text = key.label
                textSize = customTextSize ?: if (key.label.length == 1 && key.action == KeyAction.NONE) 17f else 12.5f
                isAllCaps = false
                maxLines = 2
                ellipsize = null
                gravity = Gravity.CENTER
                includeFontPadding = true
                setPadding((1 * density).toInt(), 0, (1 * density).toInt(), 0)
                background = if (special) {
                    createKeyDrawable(palette.keySpecial, palette.keySpecialPressed, palette.strokeColor)
                } else {
                    createKeyDrawable(palette.keyNormal, palette.keyNormalPressed, palette.strokeColor)
                }
                setTextColor(if (special) palette.keySpecialText else palette.keyText)
            }

            btn.layoutParams = LinearLayout.LayoutParams(0, keyHeight, key.flexWeight).apply {
                setMargins(margin, margin, margin, margin)
            }

            if (key.action == KeyAction.BACKSPACE) {
                btn.setOnTouchListener { _, event ->
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> {
                            vibrate()
                            currentInputConnection?.deleteSurroundingText(1, 0)
                            isDeletingHeld = true
                            mainHandler.removeCallbacks(repeatDeleteRunnable)
                            mainHandler.postDelayed(repeatDeleteRunnable, 350)
                            true
                        }
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                            isDeletingHeld = false
                            mainHandler.removeCallbacks(repeatDeleteRunnable)
                            true
                        }
                        else -> false
                    }
                }
            } else {
                btn.setOnClickListener {
                    vibrate()
                    onKey(key)
                }
            }

            if (key.action == KeyAction.VOICE) btn.setOnLongClickListener {
                vibrate(); cycleVoiceLanguage(); true
            }
            if (key.action == KeyAction.TRANSLATE) btn.setOnLongClickListener {
                vibrate(); cycleTranslateTarget(); true
            }
            row.addView(btn)
        }
        return row
    }

    private fun vibrate() {
        try {
            @Suppress("DEPRECATION")
            (getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)?.vibrate(15)
        } catch (_: Exception) { }
    }

    private fun commitMyanmarChar(raw: String) {
        val ic = currentInputConnection ?: return
        if (raw == "ေ" || raw == "\u1031") {
            if (eVowelMode == "E_FIRST") {
                ic.commitText("\u1031", 1)
                pendingEVowel = false
                return
            }
            val previous = ic.getTextBeforeCursor(1, 0)?.toString().orEmpty()
            if (previous.isNotEmpty() && previous.matches(CONSONANT_REGEX)) {
                ic.deleteSurroundingText(1, 0)
                ic.commitText(previous + "\u1031", 1)
                pendingEVowel = false
                return
            }
            pendingEVowel = true
            return
        }

        if (pendingEVowel && eVowelMode != "E_FIRST" && raw.matches(CONSONANT_REGEX)) {
            pendingEVowel = false
            ic.commitText(raw + "\u1031", 1)
            return
        }

        if (!raw.matches(MEDIAL_REGEX) && !raw.matches(VOWEL_REGEX) && raw != "ေ" && raw != "\u1031") {
            if (pendingEVowel) {
                ic.commitText("\u1031", 1)
                pendingEVowel = false
            }
        }

        if (raw.matches(MEDIAL_REGEX)) {
            val recent = ic.getTextBeforeCursor(6, 0)?.toString().orEmpty()
            val trailing = VOWEL_REGEX.findAll(recent).lastOrNull()
            if (trailing != null && trailing.range.last == recent.length - 1) {
                val vowel = trailing.value
                ic.deleteSurroundingText(vowel.length, 0)
                ic.commitText(raw + vowel, 1)
                return
            }
        }
        ic.commitText(raw, 1)
    }

    private fun onKey(key: KeyModel) {
        val ic = currentInputConnection ?: return
        when (key.action) {
            KeyAction.BACKSPACE -> {
                pendingEVowel = false
                ic.deleteSurroundingText(1, 0)
            }
            KeyAction.SHIFT -> { isShift = !isShift; refresh() }
            KeyAction.SPACE -> {
                if (pendingEVowel) { ic.commitText("\u1031", 1); pendingEVowel = false }
                ic.commitText(" ", 1)
            }
            KeyAction.ENTER -> {
                if (pendingEVowel) { ic.commitText("\u1031", 1); pendingEVowel = false }
                ic.commitText("\n", 1)
            }
            KeyAction.SWITCH_TO_NUMBERS -> { mode = Mode.NUMBERS; refresh() }
            KeyAction.SWITCH_TO_SYMBOLS -> { mode = Mode.SYMBOLS; refresh() }
            KeyAction.SWITCH_TO_LETTERS -> { mode = Mode.LETTERS; refresh() }
            KeyAction.SWITCH_TO_EMOJI -> { mode = if (mode == Mode.EMOJI) Mode.LETTERS else Mode.EMOJI; refresh() }
            KeyAction.SWITCH_LANGUAGE -> {
                if (pendingEVowel) { ic.commitText("\u1031", 1); pendingEVowel = false }
                cycleInputLanguage()
            }
            KeyAction.VOICE -> toggleVoiceListening()
            KeyAction.TRANSLATE -> performTranslate()
            KeyAction.SWITCH_KEYBOARD -> {
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            }
            KeyAction.SEND -> {
                if (pendingEVowel) { ic.commitText("\u1031", 1); pendingEVowel = false }
                val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
                    ?: EditorInfo.IME_ACTION_UNSPECIFIED
                if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    ic.performEditorAction(action)
                } else ic.commitText("\n", 1)
                if (isListening) stopVoiceListening()
            }
            KeyAction.NONE -> {
                val raw = key.output.ifEmpty { key.label }
                val output = if (isShift && currentLang == InputLang.ENGLISH) raw.uppercase() else raw
                if (currentLang == InputLang.MYANMAR && mode == Mode.LETTERS && output.length == 1) {
                    commitMyanmarChar(output)
                } else {
                    if (pendingEVowel) { ic.commitText("\u1031", 1); pendingEVowel = false }
                    ic.commitText(output, 1)
                }
                if (isShift && currentLang != InputLang.ENGLISH) { isShift = false; refresh() }
            }
        }
    }

    private fun cycleTranslateTarget() {
        translateTarget = when (translateTarget) { "th" -> "en"; "en" -> "my"; else -> "th" }
        val label = when (translateTarget) { "th" -> "ထိုင်းဘာသာ"; "en" -> "အင်္ဂလိပ်ဘာသာ"; else -> "မြန်မာဘာသာ" }
        Toast.makeText(this, "ဘာသာပြန်ရည်မှန်းချက်: $label", Toast.LENGTH_SHORT).show()
        refresh()
    }

    private fun performTranslate() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(2000, 0)?.toString().orEmpty()
        val after = ic.getTextAfterCursor(2000, 0)?.toString().orEmpty()
        val text = before + after
        if (text.isBlank()) {
            Toast.makeText(this, "ဘာသာပြန်ဖို့ စာသားရိုက်ထည့်ပါဦး", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(this, "ဘာသာပြန်နေသည်...", Toast.LENGTH_SHORT).show()
        Thread {
            val translated = translateText(text, translateTarget)
            mainHandler.post {
                val live = currentInputConnection ?: return@post
                if (!translated.isNullOrBlank()) {
                    live.beginBatchEdit()
                    live.finishComposingText()
                    live.deleteSurroundingText(before.length, after.length)
                    live.commitText(translated, 1)
                    live.endBatchEdit()
                } else Toast.makeText(this, "ဘာသာပြန်မရပါ၊ အင်တာနက်ချိတ်ဆက်မှုကို စစ်ဆေးပါ", Toast.LENGTH_SHORT).show()
            }
        }.start()
    }

    private fun translateText(text: String, target: String): String? {
        val encoded = try { URLEncoder.encode(text, "UTF-8") } catch (_: Exception) { return null }
        val endpoints = listOf(
            "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=$target&dt=t&q=$encoded",
            "https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl=auto&tl=$target&q=$encoded"
        )
        for (endpoint in endpoints) {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Android)")
                }
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                parseTranslateResponse(response)?.takeIf { it.isNotBlank() }?.let { return it }
            } catch (_: Exception) {
            } finally {
                connection?.disconnect()
            }
        }
        return null
    }

    private fun parseTranslateResponse(response: String): String? {
        return try {
            val root = JSONArray(response)
            val sentences = root.getJSONArray(0)
            buildString {
                for (i in 0 until sentences.length()) {
                    val part = sentences.optJSONArray(i) ?: continue
                    append(part.optString(0, ""))
                }
            }.trim().ifBlank { null }
        } catch (_: Exception) {
            try { JSONArray(response).optString(0, "").ifBlank { null } } catch (_: Exception) { null }
        }
    }

    private fun cycleVoiceLanguage() {
        voiceLanguage = when (voiceLanguage) { "my-MM" -> "en-US"; "en-US" -> "th-TH"; else -> "my-MM" }
        val label = when (voiceLanguage) {
            "my-MM" -> "🎙️ 🇲🇲 မြန်မာအသံ"
            "en-US" -> "🎙️ 🇺🇸 အင်္ဂလိပ်အသံ"
            else -> "🎙️ 🇹🇭 ไทย"
        }
        Toast.makeText(this, label, Toast.LENGTH_SHORT).show()
        refresh()
        if (isListening) { stopVoiceListening(); startVoiceListening() }
    }

    private fun toggleVoiceListening() {
        if (isListening) stopVoiceListening() else startVoiceListening()
    }

    private fun startVoiceListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "ဒီဖုန်းမှာ အသံဖမ်းစနစ် မရှိပါ", Toast.LENGTH_SHORT).show()
            return
        }
        isListening = true
        refresh()
        launchRecognition()
    }

    private fun stopVoiceListening() {
        isListening = false
        mainHandler.removeCallbacksAndMessages(null)
        try { speechRecognizer?.stopListening(); speechRecognizer?.destroy() } catch (_: Exception) { }
        speechRecognizer = null
        refresh()
    }

    private fun launchRecognition() {
        if (!isListening) return
        try { speechRecognizer?.destroy() } catch (_: Exception) { }
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLanguage)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}

            override fun onError(error: Int) {
                if (!isListening) return
                if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                    Toast.makeText(this@MyanmarKeyboardService, "မိုက်ခရိုဖုန်း ခွင့်ပြုချက်ပေးပါ", Toast.LENGTH_SHORT).show()
                    stopVoiceListening()
                } else if (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                    mainHandler.postDelayed({ launchRecognition() }, 200)
                } else mainHandler.postDelayed({ launchRecognition() }, 900)
            }

            override fun onResults(results: Bundle?) {
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!text.isNullOrBlank()) currentInputConnection?.commitText("$text ", 1)
                if (isListening) mainHandler.postDelayed({ launchRecognition() }, 200)
            }
        })
        try { speechRecognizer?.startListening(intent) } catch (_: Exception) { stopVoiceListening() }
    }

    override fun onFinishInput() {
        super.onFinishInput()
        isDeletingHeld = false
        mainHandler.removeCallbacks(repeatDeleteRunnable)
        if (isListening) stopVoiceListening()
    }

    override fun onDestroy() {
        super.onDestroy()
        isDeletingHeld = false
        mainHandler.removeCallbacksAndMessages(null)
        try { speechRecognizer?.destroy() } catch (_: Exception) { }
        instance = null
    }
}
