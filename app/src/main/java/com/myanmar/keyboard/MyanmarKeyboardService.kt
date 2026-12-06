package com.myanmar.keyboard

import android.content.Context
import android.inputmethodservice.InputMethodService
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Vibrator
import android.view.inputmethod.InputMethodManager
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.View
import android.view.inputmethod.EditorInfo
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
    }

    enum class Mode { LETTERS, NUMBERS, SYMBOLS, EMOJI }

    private var mode = Mode.LETTERS
    private var isShift = false
    private var isEnglish = false
    private var isListening = false
    private var speechRecognizer: SpeechRecognizer? = null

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
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setBackgroundColor(resources.getColor(R.color.keyboard_bg, theme))

        when (mode) {
            Mode.LETTERS -> {
                val topRow = when {
                    isShift -> MyanmarLayout.lettersRow1Shift
                    isEnglish -> MyanmarLayout.englishNumbersRow1
                    else -> MyanmarLayout.numbersRow1
                }
                container.addView(buildRow(topRow))
                container.addView(buildRow(caseRow(if (isShift) MyanmarLayout.lettersRow2Shift else if (isEnglish) MyanmarLayout.englishRow1 else MyanmarLayout.lettersRow2)))
                container.addView(buildRow(caseRow(if (isShift) MyanmarLayout.lettersRow3Shift else if (isEnglish) MyanmarLayout.englishRow2 else MyanmarLayout.lettersRow3)))
                container.addView(buildRow(shiftRow(if (isShift) MyanmarLayout.lettersRow4Shift else if (isEnglish) MyanmarLayout.englishRow3 else MyanmarLayout.lettersRow4)))
                container.addView(buildRow(bottomRow()))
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
                container.addView(buildRow(listOf(KeyModel("ABC", action = KeyAction.SWITCH_TO_LETTERS, flexWeight = 2f), KeyModel("⌫", action = KeyAction.BACKSPACE))))
            }
        }
        return container
    }

    private fun caseRow(row: List<KeyModel>): List<KeyModel> = row

    private fun shiftRow(row: List<KeyModel>): List<KeyModel> {
        val shiftKey = KeyModel(if (isShift) "⇧" else "⇧", action = KeyAction.SHIFT, flexWeight = 1.5f)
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

    private fun langKey() = KeyModel(if (isEnglish) "မြန်" else "EN", action = KeyAction.SWITCH_LANGUAGE)
    private fun emojiKey() = KeyModel("😊", action = KeyAction.SWITCH_TO_EMOJI)
    private fun micKey() = KeyModel(if (isListening) "🔴" else "🎙️", action = KeyAction.VOICE)
    private fun translateKey() = KeyModel("🌍", action = KeyAction.TRANSLATE)
    private fun switchKeyboardKey() = KeyModel("🌐", action = KeyAction.SWITCH_KEYBOARD)
    private fun stopKey() = KeyModel("⏹ ရပ်မည်", action = KeyAction.VOICE, flexWeight = 2.5f)
    private fun sendKey() = KeyModel("➤ ပို့မည်", action = KeyAction.SEND, flexWeight = 2.5f)

    private fun bottomRow(): List<KeyModel> {
        if (isListening) {
            return listOf(
                stopKey(),
                KeyModel(" ", output = " ", action = KeyAction.SPACE, flexWeight = 2f),
                sendKey()
            )
        }
        val numKey = if (mode == Mode.LETTERS)
            KeyModel("123", action = KeyAction.SWITCH_TO_NUMBERS, flexWeight = 1.5f)
        else
            KeyModel("ABC", action = KeyAction.SWITCH_TO_LETTERS, flexWeight = 1.5f)
        val keys = mutableListOf(numKey, switchKeyboardKey(), micKey())
        if (mode == Mode.LETTERS) {
            keys.add(langKey())
            keys.add(emojiKey())
            keys.add(translateKey())
        }
        keys.add(KeyModel(",", flexWeight = 0.8f))
        keys.add(KeyModel(" ", output = " ", action = KeyAction.SPACE, flexWeight = 4f))
        keys.add(KeyModel(".", flexWeight = 0.8f))
        keys.add(KeyModel("⏎", action = KeyAction.ENTER, flexWeight = 1.5f))
        return keys
    }

    private fun buildRow(keys: List<KeyModel>): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        val rowPaddingPx = (4 * resources.displayMetrics.density).toInt()
        row.setPadding(rowPaddingPx, rowPaddingPx, rowPaddingPx, 0)

        for (key in keys) {
            val isSpecial = key.action != KeyAction.NONE
            val btn = Button(this)
            btn.text = key.label
            btn.textSize = if (key.label.length > 1 && key.action == KeyAction.NONE) 20f else 18f
            btn.isAllCaps = false
            btn.setBackgroundResource(if (isSpecial) R.drawable.key_bg_special_selector else R.drawable.key_bg_selector)
            btn.setTextColor(resources.getColor(if (isSpecial) R.color.key_special_text else R.color.key_text, theme))

            val params = LinearLayout.LayoutParams(0, (48 * resources.displayMetrics.density).toInt(), key.flexWeight)
            val marginPx = (2 * resources.displayMetrics.density).toInt()
            params.setMargins(marginPx, marginPx, marginPx, marginPx)
            btn.layoutParams = params

            btn.setOnClickListener {
                vibrate()
                onKey(key)
            }

            if (key.action == KeyAction.VOICE) {
                btn.setOnLongClickListener {
                    cycleVoiceLanguage()
                    true
                }
            }
            if (key.action == KeyAction.TRANSLATE) {
                btn.setOnLongClickListener {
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
            vibrator?.vibrate(15)
        } catch (e: Exception) {
        }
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
                mode = Mode.EMOJI
                refresh()
            }
            KeyAction.SWITCH_LANGUAGE -> {
                isEnglish = !isEnglish
                refresh()
            }
            KeyAction.VOICE -> toggleVoiceListening()
            KeyAction.TRANSLATE -> performTranslate()
            KeyAction.SWITCH_KEYBOARD -> {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }
            KeyAction.SEND -> {
                val info = currentInputEditorInfo
                val actionId = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_UNSPECIFIED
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
                val output = if (isShift && isEnglish) key.output.uppercase() else key.output
                ic.commitText(output, 1)
                if (isShift && !isEnglish) {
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
            Handler(Looper.getMainLooper()).post {
                val liveIc = currentInputConnection
                if (liveIc == null) {
                    return@post
                }
                if (translated != null) {
                    liveIc.beginBatchEdit()
                    liveIc.finishComposingText()
                    liveIc.deleteSurroundingText(beforeLen, afterLen)
                    liveIc.commitText(translated, 1)
                    liveIc.endBatchEdit()
                } else {
                    Toast.makeText(this, "ဘာသာပြန်မရပါ၊ အင်တာနက်ချိတ်ဆက်မှုကို စစ်ဆေးပါ", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun translateText(text: String, targetLang: String): String? {
        val encoded = try {
            URLEncoder.encode(text, "UTF-8")
        } catch (e: Exception) {
            return null
        }

        val endpoints = listOf(
            "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=$targetLang&dt=t&q=$encoded",
            "https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl=auto&tl=$targetLang&q=$encoded"
        )

        for (urlStr in endpoints) {
            try {
                val url = URL(urlStr)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android)")

                val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()

                val result = parseTranslateResponse(responseText)
                if (!result.isNullOrBlank()) {
                    return result
                }
            } catch (e: Exception) {
                // try next endpoint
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
        } catch (e: Exception) {
            try {
                val root = JSONArray(responseText)
                val first = root.get(0)
                if (first is String) first else null
            } catch (e2: Exception) {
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
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (e: Exception) {
        }
        speechRecognizer = null
        refresh()
    }

    private fun launchRecognition() {
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        val intent = android.content.Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLanguage)
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)

        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                if (!isListening) return
                when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                        launchRecognition()
                    }
                    else -> {
                        launchRecognition()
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
                    launchRecognition()
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        try {
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            isListening = false
            refresh()
        }
    }

    override fun onFinishInput() {
        super.onFinishInput()
        if (isListening) {
            stopVoiceListening()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            speechRecognizer?.destroy()
        } catch (e: Exception) {
        }
        instance = null
    }
}
