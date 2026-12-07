package com.myanmar.keyboard

import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Vibrator
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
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

    companion object {
        var instance: MyanmarKeyboardService? = null
        var voiceLanguage = "my-MM"
        var translateTarget = "th"

        private val CONSONANT_REGEX = Regex("[က-အ]")
        private val MEDIAL_REGEX = Regex("[ျြွှ]")
        private val VOWEL_REGEX = Regex("[ါာိီုူဲောော်ိုံ]")
    }

    enum class Mode { LETTERS, NUMBERS, SYMBOLS, EMOJI }
    enum class InputLang { MYANMAR, THAI, ENGLISH }

    private var mode = Mode.LETTERS
    private var currentLang = InputLang.MYANMAR
    private var isShift = false
    private var isListening = false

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

    override fun onCreateInputView(): View {
        return buildKeyboard()
    }

    private fun refresh() {
        setInputView(buildKeyboard())
    }

    private fun buildKeyboard(): View {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(resources.getColor(R.color.keyboard_bg, theme))
            val bottomPad = (6 * resources.displayMetrics.density).toInt()
            setPadding(0, 0, 0, bottomPad)
        }

        // အပေါ်ဆုံး လုပ်ဆောင်ချက်တန်း (Top Toolbar)
        container.addView(buildRow(topToolbarRow(), customHeightDp = 40, customTextSize = 13f))

        when (mode) {
            Mode.LETTERS -> {
                when (currentLang) {
                    InputLang.MYANMAR -> {
                        val topRow = if (isShift) MyanmarLayout.lettersRow1Shift else MyanmarLayout.numbersRow1
                        val row2 = if (isShift) MyanmarLayout.lettersRow2Shift else MyanmarLayout.lettersRow2
                        val row3 = if (isShift) MyanmarLayout.lettersRow3Shift else MyanmarLayout.lettersRow3
                        val row4 = if (isShift) MyanmarLayout.lettersRow4Shift else MyanmarLayout.lettersRow4

                        container.addView(buildRow(topRow))
                        container.addView(buildRow(row2))
                        container.addView(buildRow(row3))
                        container.addView(buildRow(shiftRow(row4)))
                        container.addView(buildRow(bottomRow()))
                    }

                    InputLang.THAI -> {
                        val topRow = if (isShift) MyanmarLayout.thaiRow1Shift else MyanmarLayout.thaiNumbersRow1
                        val row2 = if (isShift) MyanmarLayout.thaiRow2Shift else MyanmarLayout.thaiRow1
                        val row3 = if (isShift) MyanmarLayout.thaiRow3Shift else MyanmarLayout.thaiRow2
                        val row4 = if (isShift) MyanmarLayout.thaiRow4Shift else MyanmarLayout.thaiRow3

                        container.addView(buildRow(topRow))
                        container.addView(buildRow(row2))
                        container.addView(buildRow(row3))
                        container.addView(buildRow(shiftRow(row4)))
                        container.addView(buildRow(bottomRow()))
                    }

                    InputLang.ENGLISH -> {
                        container.addView(buildRow(MyanmarLayout.englishNumbersRow1))
                        container.addView(buildRow(MyanmarLayout.englishRow1))
                        container.addView(buildRow(MyanmarLayout.englishRow2))
                        container.addView(buildRow(shiftRow(MyanmarLayout.englishRow3)))
                        container.addView(buildRow(bottomRow()))
                    }
                }
            }

            Mode.NUMBERS -> {
                container.addView(buildRow(MyanmarLayout.numbersRow1))
                container.addView(buildRow(MyanmarLayout.numbersRow2))
                container.addView(buildRow(symbolSwitchRow(toSymbols = true)))
                container.addView(buildRow(bottomRow()))
            }

            Mode.SYMBOLS -> {
                container.addView(buildRow(MyanmarLayout.symbolsRow1))
                container.addView(buildRow(MyanmarLayout.symbolsRow2))
                container.addView(buildRow(symbolSwitchRow(toSymbols = false)))
                container.addView(buildRow(bottomRow()))
            }

            Mode.EMOJI -> {
                container.addView(buildRow(MyanmarLayout.emojiRow1))
                container.addView(buildRow(MyanmarLayout.emojiRow2))
                container.addView(buildRow(MyanmarLayout.emojiRow3))
                container.addView(
                    buildRow(
                        listOf(
                            KeyModel("ABC", action = KeyAction.SWITCH_TO_LETTERS, flexWeight = 2f),
                            KeyModel("⌫", action = KeyAction.BACKSPACE, flexWeight = 1.5f)
                        )
                    )
                )
            }
        }
        return container
    }

    // အပေါ်တန်း ခလုတ်များ (ကီးဘုတ်ပြောင်း၊ အသံ၊ ဘာသာပြန်၊ Emoji)
    private fun topToolbarRow(): List<KeyModel> {
        if (isListening) {
            return listOf(
                KeyModel("⏹ အသံရပ်မည်", action = KeyAction.VOICE, flexWeight = 1.5f),
                KeyModel("➤ ပို့မည်", action = KeyAction.SEND, flexWeight = 1.5f)
            )
        }
        val translateLabel = when (translateTarget) {
            "th" -> "🌍 ထိုင်းပြန်"
            "en" -> "🌍 Engပြန်"
            else -> "🌍 မြန်မာပြန်"
        }
        val voiceLabel = when (voiceLanguage) {
            "my-MM" -> "🎙️ မြန်မာ"
            "en-US" -> "🎙️ Eng"
            else -> "🎙️ ထိုင်း"
        }
        return listOf(
            KeyModel("🌐 ကီးဘုတ်", action = KeyAction.SWITCH_KEYBOARD, flexWeight = 1.1f),
            KeyModel(voiceLabel, action = KeyAction.VOICE, flexWeight = 1.1f),
            KeyModel(translateLabel, action = KeyAction.TRANSLATE, flexWeight = 1.2f),
            KeyModel("😊 Emoji", action = KeyAction.SWITCH_TO_EMOJI, flexWeight = 1.0f)
        )
    }

    private fun shiftRow(row: List<KeyModel>): List<KeyModel> {
        val shiftLabel = if (isShift) "⬆" else "⇧"
        val shiftKey = KeyModel(shiftLabel, action = KeyAction.SHIFT, flexWeight = 1.5f)
        val backspaceKey = KeyModel("⌫", action = KeyAction.BACKSPACE, flexWeight = 1.5f)
        return listOf(shiftKey) + row + listOf(backspaceKey)
    }

    private fun symbolSwitchRow(toSymbols: Boolean): List<KeyModel> {
        val switchKey = if (toSymbols)
            KeyModel("#+=", action = KeyAction.SWITCH_TO_SYMBOLS, flexWeight = 1.5f)
        else
            KeyModel("123", action = KeyAction.SWITCH_TO_NUMBERS, flexWeight = 1.5f)
        val backspaceKey = KeyModel("⌫", action = KeyAction.BACKSPACE, flexWeight = 1.5f)
        val middleRow = if (toSymbols) MyanmarLayout.symbolsRow3 else MyanmarLayout.numbersRow3
        return listOf(switchKey) + middleRow + listOf(backspaceKey)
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
        refresh()
    }

    // အောက်ဆုံးတန်း ခလုတ်များ
    private fun bottomRow(): List<KeyModel> {
        val numKey = if (mode == Mode.LETTERS)
            KeyModel("123", action = KeyAction.SWITCH_TO_NUMBERS, flexWeight = 1.4f)
        else
            KeyModel("ABC", action = KeyAction.SWITCH_TO_LETTERS, flexWeight = 1.4f)

        val keys = mutableListOf(numKey)
        if (mode == Mode.LETTERS) {
            keys.add(langKey())
        }
        keys.add(KeyModel(",", output = ",", flexWeight = 0.9f))
        keys.add(KeyModel("Space", output = " ", action = KeyAction.SPACE, flexWeight = 4.5f))
        keys.add(KeyModel(".", output = ".", flexWeight = 0.9f))
        keys.add(KeyModel("⏎", action = KeyAction.ENTER, flexWeight = 1.5f))
        return keys
    }

    private fun buildRow(
        keys: List<KeyModel>,
        customHeightDp: Int = 46,
        customTextSize: Float? = null
    ): LinearLayout {
        val density = resources.displayMetrics.density
        val rowPaddingPx = (4 * density).toInt()
        val keyHeightPx = (customHeightDp * density).toInt()
        val marginPx = (2 * density).toInt()

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(rowPaddingPx, rowPaddingPx, rowPaddingPx, 0)
        }

        for (key in keys) {
            val isSpecial = key.action != KeyAction.NONE
            val btn = Button(this).apply {
                text = key.label
                textSize = customTextSize
                    ?: if (key.label.length == 1 && key.action == KeyAction.NONE) 19f else 14f
                isAllCaps = false
                setPadding(2, 0, 2, 0)
                setBackgroundResource(
                    if (isSpecial) R.drawable.key_bg_special_selector else R.drawable.key_bg_selector
                )
                setTextColor(
                    resources.getColor(
                        if (isSpecial) R.color.key_special_text else R.color.key_text,
                        theme
                    )
                )
            }

            val params = LinearLayout.LayoutParams(0, keyHeightPx, key.flexWeight).apply {
                setMargins(marginPx, marginPx, marginPx, marginPx)
            }
            btn.layoutParams = params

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

            if (key.action == KeyAction.VOICE) {
                btn.setOnLongClickListener {
                    vibrate()
                    cycleVoiceLanguage()
                    true
                }
            }

            if (key.action == KeyAction.TRANSLATE) {
                btn.setOnLongClickListener {
                    vibrate()
                    cycleTranslateTarget()
                    true
                }
            }

            row.addView(btn)
        }
        return row
    }

    private fun vibrate() {
        try {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            @Suppress("DEPRECATION")
            vibrator?.vibrate(15)
        } catch (_: Exception) {
        }
    }

    // ---------- Myanmar Unicode ordering rules ----------

    private fun commitMyanmarChar(rawChar: String) {
        val ic = currentInputConnection ?: return

        if (rawChar == "ေ" || rawChar == "\u1031") {
            val prev1 = ic.getTextBeforeCursor(1, 0)?.toString() ?: ""
            if (prev1.isNotEmpty() && prev1.matches(CONSONANT_REGEX)) {
                ic.deleteSurroundingText(1, 0)
                ic.commitText(prev1 + "\u1031", 1)
                return
            }
            ic.commitText("\u1031", 1)
            return
        }

        if (rawChar.matches(MEDIAL_REGEX)) {
            val recent = ic.getTextBeforeCursor(6, 0)?.toString() ?: ""
            if (recent.isNotEmpty()) {
                val trailingVowels = VOWEL_REGEX.findAll(recent).lastOrNull()
                if (trailingVowels != null && trailingVowels.range.last == recent.length - 1) {
                    val vowelStr = trailingVowels.value
                    ic.deleteSurroundingText(vowelStr.length, 0)
                    ic.commitText(rawChar + vowelStr, 1)
                    return
                }
            }
        }

        ic.commitText(rawChar, 1)
    }

    private fun onKey(key: KeyModel) {
        val ic = currentInputConnection ?: return
        when (key.action) {
            KeyAction.BACKSPACE -> ic.deleteSurroundingText(1, 0)

            KeyAction.SHIFT -> {
                isShift = !isShift
                refresh()
            }

            KeyAction.SPACE -> ic.commitText(" ", 1)

            KeyAction.ENTER -> ic.commitText("\n", 1)

            KeyAction.SWITCH_TO_NUMBERS -> {
                mode = Mode.NUMBERS
                refresh()
            }

            KeyAction.SWITCH_TO_SYMBOLS -> {
                mode = Mode.SYMBOLS
                refresh()
            }

            KeyAction.SWITCH_TO_LETTERS -> {
                mode = Mode.LETTERS
                refresh()
            }

            KeyAction.SWITCH_TO_EMOJI -> {
                mode = if (mode == Mode.EMOJI) Mode.LETTERS else Mode.EMOJI
                refresh()
            }

            KeyAction.SWITCH_LANGUAGE -> cycleInputLanguage()

            KeyAction.VOICE -> toggleVoiceListening()

            KeyAction.TRANSLATE -> performTranslate()

            KeyAction.SWITCH_KEYBOARD -> {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }

            KeyAction.SEND -> {
                val info = currentInputEditorInfo
                val actionId = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
                    ?: EditorInfo.IME_ACTION_UNSPECIFIED
                if (actionId != EditorInfo.IME_ACTION_NONE && actionId != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    ic.performEditorAction(actionId)
                } else {
                    ic.commitText("\n", 1)
                }
                if (isListening) {
                    stopVoiceListening()
                }
            }

            KeyAction.NONE -> {
                val rawOut = key.output.ifEmpty { key.label }
                val isEng = currentLang == InputLang.ENGLISH
                val output = if (isShift && isEng) rawOut.uppercase() else rawOut

                if (currentLang == InputLang.MYANMAR && mode == Mode.LETTERS && output.length == 1) {
                    commitMyanmarChar(output)
                } else {
                    ic.commitText(output, 1)
                }

                if (isShift && !isEng) {
                    isShift = false
                    refresh()
                }
            }
        }
    }

    // ---------- Translate feature ----------

    private fun cycleTranslateTarget() {
        translateTarget = when (translateTarget) {
            "th" -> "en"
            "en" -> "my"
            else -> "th"
        }
        val label = when (translateTarget) {
            "th" -> "ထိုင်းဘာသာ"
            "en" -> "အင်္ဂလိပ်ဘာသာ"
            else -> "မြန်မာဘာသာ"
        }
        Toast.makeText(this, "ဘာသာပြန်ရည်မှန်းချက်: $label", Toast.LENGTH_SHORT).show()
        refresh()
    }

    private fun performTranslate() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(2000, 0)?.toString() ?: ""
        val after = ic.getTextAfterCursor(2000, 0)?.toString() ?: ""
        val fullText = before + after

        if (fullText.isBlank()) {
            Toast.makeText(this, "ဘာသာပြန်ဖို့ စာသားရိုက်ထည့်ပါဦး", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "ဘာသာပြန်နေသည်...", Toast.LENGTH_SHORT).show()

        val beforeLen = before.length
        val afterLen = after.length

        Thread {
            val translated = translateText(fullText, translateTarget)
            mainHandler.post {
                val liveIc = currentInputConnection ?: return@post
                if (!translated.isNullOrBlank()) {
                    liveIc.beginBatchEdit()
                    liveIc.finishComposingText()
                    liveIc.deleteSurroundingText(beforeLen, afterLen)
                    liveIc.commitText(translated, 1)
                    liveIc.endBatchEdit()
                } else {
                    Toast.makeText(
                        this,
                        "ဘာသာပြန်မရပါ၊ အင်တာနက်ချိတ်ဆက်မှုကို စစ်ဆေးပါ",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }.start()
    }

    private fun translateText(text: String, targetLang: String): String? {
        val encoded = try {
            URLEncoder.encode(text, "UTF-8")
        } catch (_: Exception) {
            return null
        }

        val endpoints = listOf(
            "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=$targetLang&dt=t&q=$encoded",
            "https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl=auto&tl=$targetLang&q=$encoded"
        )

        for (urlStr in endpoints) {
            var conn: HttpURLConnection? = null
            try {
                val url = URL(urlStr)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 8000
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Android)")
                }

                val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                val result = parseTranslateResponse(responseText)
                if (!result.isNullOrBlank()) {
                    return result
                }
            } catch (_: Exception) {
            } finally {
                conn?.disconnect()
            }
        }
        return null
    }

    private fun parseTranslateResponse(responseText: String): String? {
        return try {
            val root = JSONArray(responseText)
            val sentences = root.getJSONArray(0)
            val sb = StringBuilder()
            for (i in 0 until sentences.length()) {
                val part = sentences.optJSONArray(i) ?: continue
                sb.append(part.optString(0, ""))
            }
            sb.toString().trim()
        } catch (_: Exception) {
            try {
                val root = JSONArray(responseText)
                val first = root.optString(0, "")
                first.ifBlank { null }
            } catch (_: Exception) {
                null
            }
        }
    }

    // ---------- Voice typing feature ----------

    private fun cycleVoiceLanguage() {
        voiceLanguage = when (voiceLanguage) {
            "my-MM" -> "en-US"
            "en-US" -> "th-TH"
            else -> "my-MM"
        }
        val label = when (voiceLanguage) {
            "my-MM" -> "မြန်မာအသံ"
            "en-US" -> "အင်္ဂလိပ်အသံ"
            else -> "ထိုင်းအသံ"
        }
        Toast.makeText(this, "အသံရိုက်ရန် ဘာသာစကား: $label", Toast.LENGTH_SHORT).show()
        refresh()
        if (isListening) {
            stopVoiceListening()
            startVoiceListening()
        }
    }

    private fun toggleVoiceListening() {
        if (isListening) {
            stopVoiceListening()
        } else {
            startVoiceListening()
        }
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
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        speechRecognizer = null
        refresh()
    }

    private fun launchRecognition() {
        if (!isListening) return
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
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

            override fun onError(error: Int) {
                if (!isListening) return
                when (error) {
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                        Toast.makeText(
                            this@MyanmarKeyboardService,
                            "မိုက်ခရိုဖုန်း ခွင့်ပြုချက် (Microphone permission) ပေးပါ",
                            Toast.LENGTH_SHORT
                        ).show()
                        stopVoiceListening()
                    }

                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                        mainHandler.postDelayed({ launchRecognition() }, 200)
                    }

                    else -> {
                        mainHandler.postDelayed({ launchRecognition() }, 900)
                    }
                }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    currentInputConnection?.commitText("$text ", 1)
                }
                if (isListening) {
                    mainHandler.postDelayed({ launchRecognition() }, 200)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        try {
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            stopVoiceListening()
        }
    }

    override fun onFinishInput() {
        super.onFinishInput()
        isDeletingHeld = false
        mainHandler.removeCallbacks(repeatDeleteRunnable)
        if (isListening) {
            stopVoiceListening()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isDeletingHeld = false
        mainHandler.removeCallbacksAndMessages(null)
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        instance = null
    }
}
