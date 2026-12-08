package com.myanmar.keyboard

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.inputmethodservice.InputMethodService
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Vibrator
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.text.TextUtils
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.Executors

class MyanmarKeyboardService : InputMethodService() {

    enum class KeyboardTheme {
        CLASSIC_DARK,
        MYANMAR_GOLD,
        THAI_BLUE
    }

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
            val targetLang = when (langName) {
                "THAI" -> InputLang.THAI
                "ENGLISH" -> InputLang.ENGLISH
                else -> InputLang.MYANMAR
            }
            instance?.applyInputLanguage(targetLang)
        }
    }

    enum class Mode { LETTERS, NUMBERS, SYMBOLS, EMOJI }
    enum class InputLang { MYANMAR, THAI, ENGLISH }

    private var mode = Mode.LETTERS
    private var currentLang = InputLang.MYANMAR
    private var isShift = false
    private var isListening = false
    private var micVolumeLevel = 0f

    private var pendingEVowel = false

    private var speechRecognizer: SpeechRecognizer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val backgroundExecutor = Executors.newSingleThreadExecutor()
    private var isDeletingHeld = false

    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false

    private lateinit var clipboardBar: LinearLayout
    private lateinit var clipboardText: TextView
    private var lastClipboardContent = ""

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
        initTtsAsync()
    }

    private fun initTtsAsync() {
        backgroundExecutor.execute {
            try {
                textToSpeech = TextToSpeech(applicationContext) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        isTtsReady = true
                    }
                }
            } catch (_: Exception) {}
        }
    }

    override fun onCreateInputView(): View {
        return buildKeyboard()
    }

    private fun refresh() {
        setInputView(buildKeyboard())
        if (lastClipboardContent.isNotBlank()) {
            showClipboardBar(lastClipboardContent)
        }
    }

    private fun applyInputLanguage(lang: InputLang) {
        currentLang = lang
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

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        checkClipboardAsync()
    }

    private fun checkClipboardAsync() {
        backgroundExecutor.execute {
            try {
                val clipService = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return@execute
                if (clipService.hasPrimaryClip()) {
                    val item = clipService.primaryClip?.getItemAt(0)
                    val text = item?.text?.toString() ?: ""
                    if (text.isNotBlank()) {
                        lastClipboardContent = text
                        mainHandler.post {
                            showClipboardBar(text)
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private fun showClipboardBar(text: String) {
        if (!::clipboardBar.isInitialized) return
        val trimmed = if (text.length > 50) text.take(47) + "..." else text
        clipboardText.text = "📋: $trimmed"
        clipboardBar.visibility = View.VISIBLE
    }

    private fun paletteFor(theme: KeyboardTheme): ThemePalette {
        return when (theme) {
            KeyboardTheme.CLASSIC_DARK -> ThemePalette(
                keyboardBg = Color.parseColor("#141821"),
                keyNormal = Color.parseColor("#252B38"),
                keyNormalPressed = Color.parseColor("#3A4357"),
                keySpecial = Color.parseColor("#1D222D"),
                keySpecialPressed = Color.parseColor("#2E3647"),
                keyText = Color.parseColor("#F5F7FA"),
                keySpecialText = Color.parseColor("#93C5FD"),
                strokeColor = Color.parseColor("#2F3748")
            )
            KeyboardTheme.MYANMAR_GOLD -> ThemePalette(
                keyboardBg = Color.parseColor("#1F1610"),
                keyNormal = Color.parseColor("#36261B"),
                keyNormalPressed = Color.parseColor("#523928"),
                keySpecial = Color.parseColor("#2A1D14"),
                keySpecialPressed = Color.parseColor("#422E20"),
                keyText = Color.parseColor("#FFF8EB"),
                keySpecialText = Color.parseColor("#FBBF24"),
                strokeColor = Color.parseColor("#4A3425")
            )
            KeyboardTheme.THAI_BLUE -> ThemePalette(
                keyboardBg = Color.parseColor("#0F1D2E"),
                keyNormal = Color.parseColor("#1C334F"),
                keyNormalPressed = Color.parseColor("#2B4D75"),
                keySpecial = Color.parseColor("#15273D"),
                keySpecialPressed = Color.parseColor("#223D5E"),
                keyText = Color.parseColor("#F0F9FF"),
                keySpecialText = Color.parseColor("#67E8F9"),
                strokeColor = Color.parseColor("#274569")
            )
        }
    }

    private fun createKeyDrawable(fillColor: Int, pressedColor: Int, strokeColor: Int): StateListDrawable {
        val density = resources.displayMetrics.density
        val radius = 6 * density
        val strokeWidth = (1 * density).toInt().coerceAtLeast(1)

        val prefs = getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE)
        val hasCustomBg = !prefs.getString(SettingsActivity.KEY_BG_IMAGE_URI, null).isNullOrBlank()

        val finalFill = if (hasCustomBg) {
            val alpha = (255 * 0.82).toInt()
            Color.argb(alpha, Color.red(fillColor), Color.green(fillColor), Color.blue(fillColor))
        } else {
            fillColor
        }

        val normalShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(finalFill)
            setStroke(strokeWidth, strokeColor)
        }

        val pressedShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(pressedColor)
            setStroke(strokeWidth, strokeColor)
        }

        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressedShape)
            addState(intArrayOf(), normalShape)
        }
    }

    private fun buildKeyboard(): View {
        val palette = paletteFor(currentTheme)
        val density = resources.displayMetrics.density

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val bottomPad = (6 * density).toInt()
            setPadding(0, 0, 0, bottomPad)
        }

        val prefs = getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE)
        val bgUriStr = prefs.getString(SettingsActivity.KEY_BG_IMAGE_URI, null)

        if (!bgUriStr.isNullOrBlank()) {
            try {
                val imageUri = Uri.parse(bgUriStr)
                contentResolver.openInputStream(imageUri)?.use { inputStream ->
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    if (bitmap != null) {
                        val drawable = BitmapDrawable(resources, bitmap).apply {
                            gravity = Gravity.FILL
                            setColorFilter(Color.parseColor("#D90A0F1A"), PorterDuff.Mode.SRC_OVER)
                        }
                        container.background = drawable
                    } else {
                        container.setBackgroundColor(palette.keyboardBg)
                    }
                }
            } catch (_: Exception) {
                container.setBackgroundColor(palette.keyboardBg)
            }
        } else {
            container.setBackgroundColor(palette.keyboardBg)
        }

        clipboardBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#E61E293B"))
            setPadding((8 * density).toInt(), (4 * density).toInt(), (8 * density).toInt(), (4 * density).toInt())
            gravity = Gravity.CENTER_VERTICAL
            visibility = View.GONE
        }

        clipboardText = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.parseColor("#F1F5F9"))
            ellipsize = TextUtils.TruncateAt.END
            maxLines = 1
            typeface = Typeface.DEFAULT
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                rightMargin = (6 * density).toInt()
            }
        }
        clipboardBar.addView(clipboardText)

        val makeMiniBtn = { txt: String, bgHex: String, onClick: () -> Unit ->
            Button(this).apply {
                text = txt
                textSize = 10f
                isAllCaps = false
                setTextColor(Color.WHITE)
                setPadding((6 * density).toInt(), 0, (6 * density).toInt(), 0)
                background = GradientDrawable().apply {
                    cornerRadius = 4 * density
                    setColor(Color.parseColor(bgHex))
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (28 * density).toInt()
                ).apply {
                    rightMargin = (4 * density).toInt()
                }
                setOnClickListener { onClick() }
            }
        }

        clipboardBar.addView(makeMiniBtn("📖 ပြန်မည်", "#0284C7") { translateClipboard() })
        clipboardBar.addView(makeMiniBtn("🔊 ဖတ်ပြ", "#059669") { speakClipboard() })
        clipboardBar.addView(makeMiniBtn("📋 Paste", "#4F46E5") { pasteClipboard() })
        clipboardBar.addView(makeMiniBtn("✕", "#475569") { clipboardBar.visibility = View.GONE })

        container.addView(clipboardBar)

        container.addView(
            buildRow(
                topToolbarRow(),
                palette,
                customHeightDp = 42,
                customTextSize = 11.5f,
                isToolbar = true
            )
        )

        when (mode) {
            Mode.LETTERS -> {
                when (currentLang) {
                    InputLang.MYANMAR -> {
                        val topRow = if (isShift) MyanmarLayout.lettersRow1Shift else MyanmarLayout.lettersRow1
                        val row2 = if (isShift) MyanmarLayout.lettersRow2Shift else MyanmarLayout.lettersRow2
                        val row3 = if (isShift) MyanmarLayout.lettersRow3Shift else MyanmarLayout.lettersRow3
                        val row4 = if (isShift) MyanmarLayout.lettersRow4Shift else MyanmarLayout.lettersRow4

                        container.addView(buildRow(topRow, palette))
                        container.addView(buildRow(row2, palette))
                        container.addView(buildRow(row3, palette))
                        container.addView(buildRow(shiftRow(row4), palette))
                        container.addView(buildRow(bottomRow(), palette))
                    }

                    InputLang.THAI -> {
                        val topRow = if (isShift) MyanmarLayout.thaiRow1Shift else MyanmarLayout.thaiNumbersRow1
                        val row2 = if (isShift) MyanmarLayout.thaiRow2Shift else MyanmarLayout.thaiRow1
                        val row3 = if (isShift) MyanmarLayout.thaiRow3Shift else MyanmarLayout.thaiRow2
                        val row4 = if (isShift) MyanmarLayout.thaiRow4Shift else MyanmarLayout.thaiRow3

                        container.addView(buildRow(topRow, palette))
                        container.addView(buildRow(row2, palette))
                        container.addView(buildRow(row3, palette))
                        container.addView(buildRow(shiftRow(row4), palette))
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
            }

            Mode.NUMBERS -> {
                container.addView(buildRow(MyanmarLayout.numbersRow1, palette))
                container.addView(buildRow(MyanmarLayout.numbersRow2, palette))
                container.addView(buildRow(symbolSwitchRow(toSymbols = true), palette))
                container.addView(buildRow(bottomRow(), palette))
            }

            Mode.SYMBOLS -> {
                container.addView(buildRow(MyanmarLayout.symbolsRow1, palette))
                container.addView(buildRow(MyanmarLayout.symbolsRow2, palette))
                container.addView(buildRow(symbolSwitchRow(toSymbols = false), palette))
                container.addView(buildRow(bottomRow(), palette))
            }

            Mode.EMOJI -> {
                container.addView(buildRow(MyanmarLayout.emojiRow1, palette))
                container.addView(buildRow(MyanmarLayout.emojiRow2, palette))
                container.addView(buildRow(MyanmarLayout.emojiRow3, palette))
                container.addView(buildRow(MyanmarLayout.emojiRow4, palette))
                container.addView(
                    buildRow(
                        listOf(
                            KeyModel("ABC", action = KeyAction.SWITCH_TO_LETTERS, flexWeight = 2f),
                            KeyModel("⌫", action = KeyAction.BACKSPACE, flexWeight = 1.5f)
                        ),
                        palette
                    )
                )
            }
        }
        return container
    }

    private fun translateClipboard() {
        if (lastClipboardContent.isBlank()) return
        Toast.makeText(this, "ဘာသာပြန်နေပါသည်...", Toast.LENGTH_SHORT).show()
        backgroundExecutor.execute {
            val translated = translateText(lastClipboardContent, translateTarget)
            mainHandler.post {
                if (!translated.isNullOrBlank()) {
                    clipboardText.text = "📖: $translated"
                } else {
                    Toast.makeText(this, "ဘာသာပြန်မရပါ", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun speakClipboard() {
        if (lastClipboardContent.isBlank()) return
        if (!isTtsReady || textToSpeech == null) {
            Toast.makeText(this, "အသံစနစ် မအားသေးပါ", Toast.LENGTH_SHORT).show()
            return
        }
        backgroundExecutor.execute {
            val textToSpeak = lastClipboardContent
            val isThai = textToSpeak.any { it in '\u0E00'..'\u0E7F' }
            val isMy = textToSpeak.any { it in '\u1000'..'\u109F' }

            val loc = when {
                isThai -> Locale("th", "TH")
                isMy -> Locale("my", "MM")
                else -> Locale.US
            }

            mainHandler.post {
                try {
                    textToSpeech?.language = loc
                    textToSpeech?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "clipboard_tts")
                    Toast.makeText(this, "ဖတ်ပြနေပါသည်... 🔊", Toast.LENGTH_SHORT).show()
                } catch (_: Exception) {}
            }
        }
    }

    private fun pasteClipboard() {
        val ic = currentInputConnection ?: return
        if (lastClipboardContent.isNotEmpty()) {
            ic.commitText(lastClipboardContent, 1)
        }
    }

    private fun topToolbarRow(): List<KeyModel> {
        val isThaiVoice = voiceLanguage.startsWith("th", ignoreCase = true)
        val isEngVoice = voiceLanguage.startsWith("en", ignoreCase = true)

        if (isListening) {
            val waveIcon = when {
                micVolumeLevel > 6f -> "● 🎙️ ▅▇▆▅"
                micVolumeLevel > 3f -> "● 🎙️ ▄▅▄▃"
                else -> "● 🎙️ ▃▂▃ "
            }
            val stopText = when {
                isThaiVoice -> "$waveIcon ฟังอยู่... [หยุด]"
                isEngVoice -> "$waveIcon Listening... [Stop]"
                else -> "$waveIcon နားထောင်နေသည်... [ရပ်ရန်]"
            }
            return listOf(
                KeyModel(stopText, action = KeyAction.VOICE, flexWeight = 1.0f)
            )
        }

        val kbLabel = when {
            isThaiVoice -> "🌐 แป้น"
            isEngVoice -> "🌐 KB"
            else -> "🌐 KB"
        }

        val voiceLabel = when {
            isThaiVoice -> "🎙️ ไทย"
            isEngVoice -> "🎙️ Eng"
            else -> "🎙️ မြန်"
        }

        val translateLabel = when {
            isThaiVoice -> when (translateTarget) {
                "my" -> "🌍 พม่า"
                "en" -> "🌍 Eng"
                else -> "🌍 ไทย"
            }
            isEngVoice -> when (translateTarget) {
                "th" -> "🌍 Thai"
                "my" -> "🌍 MM"
                else -> "🌍 EN"
            }
            else -> when (translateTarget) {
                "th" -> "🌍 ထိုင်း"
                "en" -> "🌍 Eng"
                else -> "🌍 မြန်"
            }
        }

        val clipLabel = "📋 စာဖတ်"

        return listOf(
            KeyModel(kbLabel, action = KeyAction.SWITCH_KEYBOARD, flexWeight = 0.85f),
            KeyModel(clipLabel, action = KeyAction.NONE, flexWeight = 1.0f),
            KeyModel(voiceLabel, action = KeyAction.VOICE, flexWeight = 0.95f),
            KeyModel(translateLabel, action = KeyAction.TRANSLATE, flexWeight = 1.0f),
            KeyModel("😊", action = KeyAction.SWITCH_TO_EMOJI, flexWeight = 0.65f)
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
        palette: ThemePalette,
        customHeightDp: Int = 48, // ပုဂံကီးဘုတ်ကဲ့သို့ စာလုံးကြီးကြီး ဝင်ဆံ့အောင် ခလုတ်အမြင့်ကို 48dp သို့ အနည်းငယ်မြှင့်ထားသည်
        customTextSize: Float? = null,
        isToolbar: Boolean = false
    ): LinearLayout {
        val density = resources.displayMetrics.density
        val rowPaddingPx = (4 * density).toInt()
        val keyHeightPx = (customHeightDp * density).toInt()
        val marginPx = (2 * density).toInt()
        val horizontalPad = if (isToolbar) (1 * density).toInt() else (2 * density).toInt()

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(rowPaddingPx, rowPaddingPx, rowPaddingPx, 0)
        }

        for (key in keys) {
            val isSpecial = key.action != KeyAction.NONE
            val btn = Button(this).apply {
                text = key.label
                
                // --- ပုဂံကီးဘုတ်ကဲ့သို့ စာလုံးအရွယ်အစား ကြီးကြီး၊ ထင်ရှားသော bold font ထားခြင်း ---
                textSize = customTextSize
                    ?: if (key.label.length == 1 && key.action == KeyAction.NONE) {
                        21.5f // ဗျည်း/သရများကို ၂၁.၅f အထိ ကြီးကြီး၊ ရှင်းရှင်း ပြသခြင်း
                    } else if (key.label.length <= 2) {
                        18f // စာလုံး ၂ လုံးအထိကို 18f
                    } else {
                        14.5f // Function ခလုတ်ရှည်များကို 14.5f
                    }
                
                isAllCaps = false
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                setPadding(horizontalPad, 0, horizontalPad, 0)
                typeface = Typeface.DEFAULT_BOLD // စာလုံးများကို ပိုမိုထင်ရှားစေရန် Bold စာလုံးသုံးသည်

                background = if (isSpecial) {
                    if (key.action == KeyAction.VOICE && isListening) {
                        createKeyDrawable(Color.parseColor("#991B1B"), Color.parseColor("#7F1D1D"), Color.parseColor("#B91C1C"))
                    } else {
                        createKeyDrawable(palette.keySpecial, palette.keySpecialPressed, palette.strokeColor)
                    }
                } else {
                    createKeyDrawable(palette.keyNormal, palette.keyNormalPressed, palette.strokeColor)
                }
                setTextColor(if (isSpecial) {
                    if (key.action == KeyAction.VOICE && isListening) Color.WHITE else palette.keySpecialText
                } else palette.keyText)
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
        } catch (_: Exception) {}
    }

    private fun commitMyanmarChar(rawChar: String) {
        val ic = currentInputConnection ?: return

        if (rawChar == "ေ" || rawChar == "\u1031") {
            if (eVowelMode == "E_FIRST") {
                ic.commitText("\u1031", 1)
                pendingEVowel = false
                return
            }

            val prev1 = ic.getTextBeforeCursor(1, 0)?.toString() ?: ""
            if (prev1.isNotEmpty() && prev1.matches(CONSONANT_REGEX)) {
                ic.deleteSurroundingText(1, 0)
                ic.commitText(prev1 + "\u1031", 1)
                pendingEVowel = false
                return
            }

            pendingEVowel = true
            return
        }

        if (pendingEVowel && eVowelMode != "E_FIRST" && rawChar.matches(CONSONANT_REGEX)) {
            pendingEVowel = false
            ic.commitText(rawChar + "\u1031", 1)
            return
        }

        if (!rawChar.matches(MEDIAL_REGEX) && !rawChar.matches(VOWEL_REGEX) && rawChar != "ေ" && rawChar != "\u1031") {
            if (pendingEVowel) {
                ic.commitText("\u1031", 1)
                pendingEVowel = false
            }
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
        if (key.label == "📋 စာဖတ်") {
            checkClipboardAsync()
            return
        }

        when (key.action) {
            KeyAction.BACKSPACE -> {
                pendingEVowel = false
                ic.deleteSurroundingText(1, 0)
            }

            KeyAction.SHIFT -> {
                isShift = !isShift
                refresh()
            }

            KeyAction.SPACE -> {
                if (pendingEVowel) {
                    ic.commitText("\u1031", 1)
                    pendingEVowel = false
                }
                ic.commitText(" ", 1)
            }

            KeyAction.ENTER -> {
                if (pendingEVowel) {
                    ic.commitText("\u1031", 1)
                    pendingEVowel = false
                }
                ic.commitText("\n", 1)
            }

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

            KeyAction.SWITCH_LANGUAGE -> {
                if (pendingEVowel) {
                    ic.commitText("\u1031", 1)
                    pendingEVowel = false
                }
                cycleInputLanguage()
            }

            KeyAction.VOICE -> toggleVoiceListening()

            KeyAction.TRANSLATE -> performTranslate()

            KeyAction.SWITCH_KEYBOARD -> {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }

            KeyAction.SEND -> {
                if (pendingEVowel) {
                    ic.commitText("\u1031", 1)
                    pendingEVowel = false
                }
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
                    if (pendingEVowel) {
                        ic.commitText("\u1031", 1)
                        pendingEVowel = false
                    }
                    ic.commitText(output, 1)
                }

                if (isShift && !isEng) {
                    isShift = false
                    refresh()
                }
            }
        }
    }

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

        backgroundExecutor.execute {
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
        }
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
                    connectTimeout = 5000
                    readTimeout = 5000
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

    private fun cycleVoiceLanguage() {
        voiceLanguage = when (voiceLanguage) {
            "my-MM" -> "en-US"
            "en-US" -> "th-TH"
            else -> "my-MM"
        }
        val label = when (voiceLanguage) {
            "my-MM" -> "🎙️ 🇲🇲 မြန်မာအသံ"
            "en-US" -> "🎙️ 🇺🇸 အင်္ဂလိပ်အသံ"
            else -> "🎙️ 🇹🇭 ไทย"
        }
        Toast.makeText(this, label, Toast.LENGTH_SHORT).show()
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
        micVolumeLevel = 0f
        refresh()
        launchRecognition()
    }

    private fun stopVoiceListening() {
        isListening = false
        micVolumeLevel = 0f
        mainHandler.removeCallbacksAndMessages(null)
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (_: Exception) {}
        speechRecognizer = null
        refresh()
    }

    private fun launchRecognition() {
        if (!isListening) return
        try {
            speechRecognizer?.destroy()
        } catch (_: Exception) {}
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLanguage)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
            }
            putExtra("android.speech.extra.DICTATION_MODE", true)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 2000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
        }

        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {
                if (!isListening) return
                micVolumeLevel = rmsdB.coerceIn(0f, 10f)
                mainHandler.post {
                    refresh()
                }
            }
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

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    currentInputConnection?.setComposingText(text, 1)
                }
            }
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
        } catch (_: Exception) {}
        try {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        } catch (_: Exception) {}
        backgroundExecutor.shutdown()
        instance = null
    }
}
