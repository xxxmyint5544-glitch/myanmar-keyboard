package com.myanmar.keyboard

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Vibrator
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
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

        private val MYANMAR_DICTIONARY = listOf(
            "မြတ်ဗုဒ္ဓ", "ဗုဒ္ဓ", "ဗုဒ္ဓဘာသာ", "ဓမ္မ", "သံဃာ", "သံဃာတော်", "ဘုရား", "တရားတော်",
            "ကုသိုလ်", "ပညာဒါန", "သစ္စာ", "မေတ္တာ", "ကရုဏာ", "မုဒိတာ", "ဥပေက္ခာ",
            "ဥပုသ်", "သီလ", "ဘာဝနာ", "ဝိပဿနာ", "နိဗ္ဗာန်", "သာဓု", "ဘုန်းကြီးကျောင်း",
            "ဆရာတော်", "အရှင်ဘုရား", "ကန်တော့ပါတယ်", "ဆုတောင်းပြည့်ပါစေ",
            "မင်္ဂလာ", "မင်္ဂလာပါ", "ကမ္ဘာ", "မန္တလေး", "အင်္ဂလိပ်", "သင်္ကြန်",
            "ပစ္စည်း", "စစ်ကိုင်း", "ပုဂံ", "ရန်ကုန်", "နေပြည်တော်",
            "နေကောင်းလား", "နေကောင်းကြလား", "ကျေးဇူးတင်ပါတယ်", "ဟုတ်ကဲ့ပါ", "မဟုတ်ပါဘူး",
            "အဆင်ပြေလား", "အဆင်ပြေပါတယ်", "ဘာလုပ်နေလဲ", "ထမင်းစားပြီးပြီလား", "ထမင်းစားတော့မယ်",
            "ခဏစောင့်ပါ", "ခဏနောက်ကျမယ်", "နားလည်ပါတယ်", "တောင်းပန်ပါတယ်", "ကိစ္စမရှိပါဘူး",
            "ဂရုစိုက်ပါ", "ဂရုစိုက်နော်", "ပြန်တွေ့မယ်နော်", "အလုပ်လုပ်နေတယ်", "အလုပ်ဆင်းပြီ",
            "အလုပ်ထဲရောက်နေပြီ", "ဘယ်မှာလဲ", "ဘယ်ရောက်နေပြီလဲ", "ဘယ်အချိန်လဲ", "ဘယ်လောက်လဲ",
            "ရပါတယ်", "မရပါဘူး", "ချစ်တယ်", "အရမ်းချစ်တယ်", "လွမ်းတယ်", "အရမ်းလွမ်းတယ်",
            "သတိရတယ်", "ပျော်ရွှင်ပါစေ", "ကျန်းမာပါစေ", "အောင်မြင်ပါစေ", "အိမ်ပြန်ရောက်ပြီ",
            "အိမ်ပြန်လာနေပြီ", "အခုလာနေပြီ", "ဖုန်းဆက်လိုက်မယ်", "ဖုန်းပြန်ဆက်ပေးပါ", "စာပို့လိုက်မယ်",
            "အရေးကြီးကိစ္စရှိလို့ပါ", "ခလေးတွေနေကောင်းလား", "ဘာဟင်းချက်ထားလဲ", "အိပ်တော့မယ်နော်",
            "မနက်ဖြန်တွေ့မယ်"
        )

        private val THAI_DICTIONARY = listOf(
            "สวัสดีครับ", "สวัสดีค่ะ", "สบายดีไหม", "ขอบคุณครับ", "ขอบคุณค่ะ",
            "ไม่เป็นไร", "ขอโทษครับ", "ขอโทษค่ะ", "เข้าใจแล้ว", "ไม่เข้าใจ",
            "ทำอะไรอยู่", "กินข้าวหรือยัง", "รอสักครู่", "อยู่ที่ไหน", "ราคาเท่าไหร่",
            "ได้ครับ", "ไม่ได้", "ทำงานอยู่", "กำลังไป", "ถึงบ้านแล้ว",
            "ถึงที่ทำงานแล้ว", "เลิกงานแล้ว", "กำลังกลับบ้าน", "มีธุระด่วน", "โทรกลับด้วยนะ"
        )

        private val ENGLISH_DICTIONARY = listOf(
            "Hello", "How are you?", "Thank you", "Yes", "No",
            "Please", "Sorry", "No problem", "Okay", "Where are you?",
            "What are you doing?", "Wait a moment", "I understand", "Take care", "See you",
            "Good morning", "Good night", "I am working", "On my way", "Call me",
            "I miss you", "I love you", "I am home", "At work now", "Finished work",
            "Urgent matter"
        )

        private val QUICK_CATEGORIES_MY = listOf(
            "👨‍👩‍👧‍👦 မိသားစု",
            "❤️ ချစ်သူ",
            "💑 အိမ်ထောင်ဖက်",
            "🤝 သူငယ်ချင်း",
            "🚨 အရေးကြီး",
            "🙏 ဘာသာရေး"
        )

        private val QUICK_CATEGORIES_TH = listOf(
            "👨‍👩‍👧‍👦 ครอบครัว",
            "❤️ แฟน",
            "💑 คู่ชีวิต",
            "🤝 เพื่อน",
            "🚨 ด่วนมาก",
            "🙏 ทำบุญ"
        )

        private val QUICK_PHRASES_MY = mapOf(
            0 to listOf(
                "အခု အလုပ်ထဲရောက်နေပါပြီ",
                "အလုပ်ထဲမှာ အလုပ်လုပ်နေပါတယ် စိတ်မပူပါနဲ့",
                "နေကောင်းကြလား အမေနဲ့အဖေ",
                "ထမင်းစားပြီးကြပြီလား",
                "အိမ်ပြန်ရောက်ပါပြီ",
                "ကျန်းမာရေး ဂရုစိုက်ကြပါနော်",
                "အားလုံးကို သတိရနေပါတယ်",
                "ဖုန်းအားရင် ပြန်ဆက်လိုက်မယ်နော်",
                "ငွေလွှဲလိုက်ပြီနော် စစ်ကြည့်ပါဦး"
            ),
            1 to listOf(
                "အရမ်းလွမ်းနေပြီနော် ❤️",
                "ချစ်တယ် အမြဲတမ်း သတိရနေတယ်",
                "ထမင်းစားပြီးပြီလား ဘာနဲ့စားလဲ",
                "အလုပ်ပင်ပန်းနေပြီလား ဂရုစိုက်နော်",
                "အခု အလုပ်နားနေပြီ စာပြန်လို့ရပြီ",
                "အိပ်တော့မယ်နော် ကောင်းသောညပါ ❤️",
                "မနက်ဖြန် တွေ့ကြမယ်နော်",
                "စိတ်မကောက်ပါနဲ့နော် ချစ်လို့ပြောတာပါ"
            ),
            2 to listOf(
                "အလုပ်ဆင်းပြီ အိမ်ပြန်လာနေပြီနော်",
                "ဒီနေ့ ဘာဟင်းချက်ထားလဲ",
                "ခလေးတွေရော နေကောင်းကြလား",
                "အပြန်ကျရင် ဘာဝယ်ခဲ့ရမလဲ",
                "ဒီနေ့ အချိန်ပို (OT) နည်းနည်းဆင်းရမယ်",
                "အိမ်ပြန်နောက်ကျမယ်နော် စိတ်မပူနဲ့",
                "အိမ်ရောက်ရင် ဖုန်းဆက်လိုက်နော်",
                "ပင်ပန်းနေပြီလား နားနားနေနေ လုပ်နော်"
            ),
            3 to listOf(
                "ဘယ်ရောက်နေပြီလဲ သူငယ်ချင်း",
                "ထမင်းသွားစားမယ် လာခဲ့တော့",
                "အလုပ်ဆင်းတော့မလား အတူတူပြန်မယ်",
                "ခဏစောင့်ဦးနော် အခုထွက်လာပြီ",
                "ဒီနေ့ အလုပ်ရှုပ်နေလား",
                "အဆင်ပြေရဲ့လား အကူအညီလိုရင်ပြော",
                "မနက်ဖြန် အလုပ်ရှိလား",
                "ကျေးဇူးပဲ သူငယ်ချင်း"
            ),
            4 to listOf(
                "🚨 အခု အမြန်လာနေပါပြီ",
                "🚨 လမ်းပိတ်နေလို့ ခဏနောက်ကျပါမယ်",
                "🚨 အရေးကြီးကိစ္စရှိလို့ ခဏခွင့်ပြုပါ",
                "🚨 ဖုန်းခဏ အမြန်ပြန်ဆက်ပေးပါ",
                "🚨 အခုချက်ချင်း လာခဲ့ပါ",
                "🚨 စက်/အလုပ်ပိုင်း အဆင်ပြေသွားပါပြီ",
                "🚨 ขอโทษครับ มาสายนิดหน่อย (ခဏနောက်ကျပါမယ်)",
                "🚨 มีธุระด่วนครับ (အရေးကြီးကိစ္စရှိပါတယ်)"
            ),
            5 to listOf(
                "သာဓု သာဓု သာဓု 🙏",
                "ကုသိုလ်အမျှ အမျှ အမျှ ရကြပါစေ",
                "မြတ်ဗုဒ္ဓ၏ တရားတော်အတိုင်း ကျန်းမာချမ်းသာကြပါစေ 🙏",
                "ဘေးရန်ကင်းကွာ ကျန်းမာပျော်ရွှင်ကြပါစေ",
                "ဆုတောင်းပြည့်ပြီး လိုအင်ဆန္ဒ ပြည့်ဝကြပါစေ",
                "ပညာဒါန ကုသိုလ် 🙏",
                "ဗုဒ္ဓံ သရဏံ ဂစ္ဆာမိ၊ ဓမ္မံ သရဏံ ဂစ္ဆာမိ၊ သံဃံ သရဏံ ဂစ္ဆာမိ 🙏"
            )
        )

        private val QUICK_PHRASES_TH = mapOf(
            0 to listOf(
                "ตอนนี้ถึงที่ทำงานแล้วครับ/ค่ะ",
                "กำลังทำงานอยู่ที่ทำงาน ไม่ต้องเป็นห่วงนะ",
                "สบายดีไหมครับ/ค่ะ",
                "กินข้าวหรือยังครับ/ค่ะ",
                "ถึงบ้านแล้วครับ/ค่ะ",
                "ดูแลสุขภาพด้วยนะครับ/คะ",
                "คิดถึงนะครับ/คะ",
                "ว่างแล้วจะโทรกลับนะ"
            ),
            1 to listOf(
                "คิดถึงมากเลยนะ ❤️",
                "รักนะ เป็นห่วงเสมอ",
                "กินข้าวหรือยัง กินอะไร",
                "เหนื่อยไหม ดูแลตัวเองด้วยนะ",
                "กำลังจะนอนแล้วนะ ฝันดีครับ/ค่ะ ❤️",
                "พรุ่งนี้เจอกันนะ"
            ),
            2 to listOf(
                "เลิกงานแล้ว กำลังกลับบ้านนะ",
                "วันนี้ทำกับข้าวอะไรกิน",
                "ลูกๆ สบายดีไหม",
                "ขากลับให้ซื้ออะไรไหม",
                "วันนี้ทำโอที (OT) นิดหน่อยนะ",
                "ถึงบ้านแล้วโทรบอกด้วยนะ"
            ),
            3 to listOf(
                "อยู่ไหนแล้วเพื่อน",
                "ไปกินข้าวกัน มาเร็ว",
                "จะเลิกงานหรือยัง กลับด้วยกันไหม",
                "รอแป๊บนึง กำลังออกไป",
                "วันนี้ยุ่งไหม",
                "ขอบคุณมากนะเพื่อน"
            ),
            4 to listOf(
                "🚨 กำลังรีบไปครับ/ค่ะ",
                "🚨 รถติด ขอโทษที่มาสายครับ/ค่ะ",
                "🚨 มีธุระด่วน ขออนุญาตแป๊บนึงครับ/คะ",
                "🚨 รบกวนโทรกลับด่วนหน่อยครับ/คะ",
                "🚨 เดี๋ยวนี้เลยครับ/ค่ะ",
                "🚨 เรียบร้อยแล้วครับ/ค่ะ"
            ),
            5 to listOf(
                "สาธุ สาธุ สาธุ 🙏",
                "ขอให้มีความสุขและสุขภาพแข็งแรงครับ/ค่ะ 🙏",
                "ขอให้บุญรักษานะครับ/คะ"
            )
        )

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
    private var hasCommittedVoiceResult = false

    private var isQuickPanelOpen = false
    private var selectedQuickCategory = 0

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
    private var latestTranslatedClipboard = ""

    private lateinit var suggestionScroll: HorizontalScrollView
    private lateinit var suggestionContainer: LinearLayout

    private lateinit var quickPanelContainer: LinearLayout
    private lateinit var quickPhrasesContainer: LinearLayout

    private var shiftButtonRef: Button? = null
    private val letterButtons = mutableListOf<Pair<Button, KeyModel>>()

    private val repeatDeleteRunnable = object : Runnable {
        override fun run() {
            if (!isDeletingHeld) return
            currentInputConnection?.deleteSurroundingText(1, 0)
            mainHandler.post { updateSuggestions() }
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
            } catch (_: Exception) {
            }
        }
    }

    override fun onCreateInputView(): View {
        return buildKeyboard()
    }

    private fun refresh() {
        try {
            shiftButtonRef = null
            letterButtons.clear()
            setInputView(buildKeyboard())
        } catch (_: Exception) {
        }
    }

    private fun updateShiftVisualFast() {
        shiftButtonRef?.text = if (isShift) "⬆" else "⇧"
        if (currentLang == InputLang.ENGLISH && mode == Mode.LETTERS) {
            for ((btn, key) in letterButtons) {
                val base = key.output.ifEmpty { key.label }
                btn.text = if (isShift) base.uppercase() else base.lowercase()
            }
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
        refresh()
        checkClipboardAsync()
    }

    override fun onUpdateSelection(
        oldSelStart: Int, oldSelEnd: Int,
        newSelStart: Int, newSelEnd: Int,
        candidatesStart: Int, candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        mainHandler.post { updateSuggestions() }
    }

    private fun checkClipboardAsync() {
        backgroundExecutor.execute {
            try {
                val clipService = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return@execute
                if (clipService.hasPrimaryClip()) {
                    val item = clipService.primaryClip?.getItemAt(0)
                    val text = item?.text?.toString() ?: ""
                    if (text.isNotBlank() && text != lastClipboardContent) {
                        lastClipboardContent = text
                        latestTranslatedClipboard = ""
                        val autoTarget = detectSmartTargetLang(text, translateTarget)
                        val translated = translateText(text, autoTarget)
                        mainHandler.post {
                            if (!translated.isNullOrBlank()) {
                                latestTranslatedClipboard = translated
                                showClipboardBar("🌐 $translated")
                            } else {
                                showClipboardBar("📋 $text")
                            }
                        }
                    } else if (text.isNotBlank() && ::clipboardBar.isInitialized && clipboardBar.visibility != View.VISIBLE) {
                        mainHandler.post {
                            if (latestTranslatedClipboard.isNotBlank()) {
                                showClipboardBar("🌐 $latestTranslatedClipboard")
                            } else {
                                showClipboardBar("📋 $text")
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun showClipboardBar(text: String) {
        if (!::clipboardBar.isInitialized) return
        val trimmed = if (text.length > 60) text.take(57) + "..." else text
        clipboardText.text = trimmed
        clipboardBar.visibility = View.VISIBLE
    }

    private fun paletteFor(theme: KeyboardTheme): ThemePalette {
        return when (theme) {
            KeyboardTheme.CLASSIC_DARK -> ThemePalette(
                keyboardBg = Color.parseColor("#11151E"),
                keyNormal = Color.parseColor("#272E3D"),
                keyNormalPressed = Color.parseColor("#3E4961"),
                keySpecial = Color.parseColor("#1B2230"),
                keySpecialPressed = Color.parseColor("#2F3A52"),
                keyText = Color.parseColor("#FFFFFF"),
                keySpecialText = Color.parseColor("#93C5FD"),
                strokeColor = Color.parseColor("#374151")
            )
            KeyboardTheme.MYANMAR_GOLD -> ThemePalette(
                keyboardBg = Color.parseColor("#1C130D"),
                keyNormal = Color.parseColor("#3B291C"),
                keyNormalPressed = Color.parseColor("#573C29"),
                keySpecial = Color.parseColor("#2B1D14"),
                keySpecialPressed = Color.parseColor("#452F21"),
                keyText = Color.parseColor("#FFFBEB"),
                keySpecialText = Color.parseColor("#FBBF24"),
                strokeColor = Color.parseColor("#573C29")
            )
            KeyboardTheme.THAI_BLUE -> ThemePalette(
                keyboardBg = Color.parseColor("#0C1826"),
                keyNormal = Color.parseColor("#1E3857"),
                keyNormalPressed = Color.parseColor("#2E5380"),
                keySpecial = Color.parseColor("#15283E"),
                keySpecialPressed = Color.parseColor("#233F61"),
                keyText = Color.parseColor("#F0F9FF"),
                keySpecialText = Color.parseColor("#67E8F9"),
                strokeColor = Color.parseColor("#2E5380")
            )
        }
    }

    private fun createKeyDrawable(fillColor: Int, pressedColor: Int, strokeColor: Int): StateListDrawable {
        val density = resources.displayMetrics.density
        val radius = 5.5f * density
        val strokeWidth = (1.2f * density).toInt().coerceAtLeast(1)

        val normalShape = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(fillColor)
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

    private fun applyThickBoldText(view: TextView, strokeWidthDp: Float = 1.0f) {
        val density = resources.displayMetrics.density
        view.typeface = Typeface.DEFAULT_BOLD
        view.paint.apply {
            isAntiAlias = true
            isFakeBoldText = true
            flags = flags or Paint.FAKE_BOLD_TEXT_FLAG
            style = Paint.Style.FILL_AND_STROKE
            strokeWidth = strokeWidthDp * density
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }
    }

    private fun getCurrentTypedWord(): String {
        val ic = currentInputConnection ?: return ""
        val before = try {
            ic.getTextBeforeCursor(30, 0)?.toString() ?: ""
        } catch (_: Exception) {
            ""
        }
        if (before.isEmpty() || before.last().isWhitespace()) return ""
        val lastSpaceIdx = before.indexOfLast { it.isWhitespace() || it == '\n' }
        return if (lastSpaceIdx == -1) before else before.substring(lastSpaceIdx + 1)
    }

    private fun updateSuggestions() {
        if (!::suggestionContainer.isInitialized || !::suggestionScroll.isInitialized) return
        try {
            val palette = paletteFor(currentTheme)
            val density = resources.displayMetrics.density
            val currentWord = getCurrentTypedWord()

            if (currentWord.isEmpty() || mode != Mode.LETTERS || isQuickPanelOpen) {
                suggestionContainer.removeAllViews()
                suggestionScroll.visibility = View.GONE
                return
            }

            val dict = when (currentLang) {
                InputLang.MYANMAR -> MYANMAR_DICTIONARY
                InputLang.THAI -> THAI_DICTIONARY
                InputLang.ENGLISH -> ENGLISH_DICTIONARY
            }

            val matches = dict.filter {
                it.startsWith(currentWord, ignoreCase = true) && !it.equals(currentWord, ignoreCase = true)
            }.take(10)

            if (matches.isEmpty()) {
                suggestionContainer.removeAllViews()
                suggestionScroll.visibility = View.GONE
                return
            }

            suggestionScroll.visibility = View.VISIBLE
            suggestionContainer.removeAllViews()

            for (word in matches) {
                val chip = Button(this).apply {
                    text = word
                    textSize = 14.5f
                    isAllCaps = false
                    maxLines = 1
                    setTextColor(palette.keyText)
                    setPadding((9 * density).toInt(), 0, (9 * density).toInt(), 0)
                    applyThickBoldText(this, strokeWidthDp = 0.8f)
                    background = createKeyDrawable(palette.keySpecial, palette.keyNormalPressed, palette.strokeColor)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        (30 * density).toInt()
                    ).apply {
                        rightMargin = (5 * density).toInt()
                    }
                    setOnClickListener {
                        vibrate()
                        applySuggestedWord(word)
                    }
                }
                suggestionContainer.addView(chip)
            }
        } catch (_: Exception) {
            try {
                suggestionScroll.visibility = View.GONE
            } catch (_: Exception) {
            }
        }
    }

    private fun applySuggestedWord(word: String) {
        val ic = currentInputConnection ?: return
        val typed = getCurrentTypedWord()
        pendingEVowel = false
        ic.beginBatchEdit()
        if (typed.isNotEmpty() && word.startsWith(typed, ignoreCase = true)) {
            ic.deleteSurroundingText(typed.length, 0)
        }
        val suffix = if (currentLang == InputLang.ENGLISH) " " else ""
        ic.commitText(word + suffix, 1)
        ic.endBatchEdit()
        mainHandler.post { updateSuggestions() }
    }

    private fun cleanCurrentText() {
        val ic = currentInputConnection ?: return
        val before = try {
            ic.getTextBeforeCursor(2000, 0)?.toString() ?: ""
        } catch (_: Exception) {
            ""
        }
        if (before.isBlank()) {
            Toast.makeText(this, "ညှိပေးရန် စာသားရိုက်ထည့်ပါဦး", Toast.LENGTH_SHORT).show()
            return
        }

        val cleaned = before
            .replace(Regex("[ \t]{2,}"), " ")
            .replace(Regex(" *\n *"), "\n")
            .trimStart()

        if (cleaned == before) {
            Toast.makeText(this, "စာသား သပ်ရပ်နေပါပြီ ✨", Toast.LENGTH_SHORT).show()
            return
        }

        ic.beginBatchEdit()
        ic.deleteSurroundingText(before.length, 0)
        ic.commitText(cleaned, 1)
        ic.endBatchEdit()
        mainHandler.post { updateSuggestions() }
        Toast.makeText(this, "စာသားကို သပ်ရပ်အောင် ညှိပေးလိုက်ပါပြီ ✨", Toast.LENGTH_SHORT).show()
    }

    private fun moveCursor(offset: Int) {
        val ic = currentInputConnection ?: return
        try {
            val before = ic.getTextBeforeCursor(500, 0) ?: ""
            val newPos = (before.length + offset).coerceAtLeast(0)
            ic.setSelection(newPos, newPos)
        } catch (_: Exception) {
        }
    }

    private fun buildQuickPanel(palette: ThemePalette): LinearLayout {
        val density = resources.displayMetrics.density
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(palette.keySpecial)
            setPadding((5 * density).toInt(), (4 * density).toInt(), (5 * density).toInt(), (4 * density).toInt())
            visibility = if (isQuickPanelOpen) View.VISIBLE else View.GONE
        }

        val isThaiMode = currentLang == InputLang.THAI
        val categories = if (isThaiMode) QUICK_CATEGORIES_TH else QUICK_CATEGORIES_MY
        val phrasesMap = if (isThaiMode) QUICK_PHRASES_TH else QUICK_PHRASES_MY

        val topHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val catScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val catRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        categories.forEachIndexed { index, title ->
            val isSelected = index == selectedQuickCategory
            val catBtn = Button(this).apply {
                text = title
                textSize = 11.5f
                isAllCaps = false
                maxLines = 1
                setTextColor(if (isSelected) Color.WHITE else palette.keySpecialText)
                setPadding((7 * density).toInt(), 0, (7 * density).toInt(), 0)
                applyThickBoldText(this, strokeWidthDp = 0.7f)
                background = if (isSelected) {
                    createKeyDrawable(Color.parseColor("#0284C7"), Color.parseColor("#0369A1"), Color.parseColor("#38BDF8"))
                } else {
                    createKeyDrawable(palette.keyNormal, palette.keyNormalPressed, palette.strokeColor)
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (29 * density).toInt()
                ).apply {
                    rightMargin = (4 * density).toInt()
                }
                setOnClickListener {
                    vibrate()
                    selectedQuickCategory = index
                    refresh()
                }
            }
            catRow.addView(catBtn)
        }
        catScroll.addView(catRow)
        topHeader.addView(catScroll)

        val leftCursorBtn = Button(this).apply {
            text = "◀"
            textSize = 12f
            setTextColor(palette.keySpecialText)
            setPadding(0, 0, 0, 0)
            applyThickBoldText(this, strokeWidthDp = 0.75f)
            background = createKeyDrawable(palette.keyNormal, palette.keyNormalPressed, palette.strokeColor)
            layoutParams = LinearLayout.LayoutParams((28 * density).toInt(), (29 * density).toInt()).apply {
                leftMargin = (4 * density).toInt()
            }
            setOnClickListener {
                vibrate()
                moveCursor(-1)
            }
        }
        topHeader.addView(leftCursorBtn)

        val rightCursorBtn = Button(this).apply {
            text = "▶"
            textSize = 12f
            setTextColor(palette.keySpecialText)
            setPadding(0, 0, 0, 0)
            applyThickBoldText(this, strokeWidthDp = 0.75f)
            background = createKeyDrawable(palette.keyNormal, palette.keyNormalPressed, palette.strokeColor)
            layoutParams = LinearLayout.LayoutParams((28 * density).toInt(), (29 * density).toInt()).apply {
                leftMargin = (3 * density).toInt()
            }
            setOnClickListener {
                vibrate()
                moveCursor(1)
            }
        }
        topHeader.addView(rightCursorBtn)

        panel.addView(topHeader)

        val phraseScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, (4 * density).toInt(), 0, 0)
        }

        quickPhrasesContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val phrases = phrasesMap[selectedQuickCategory] ?: emptyList()
        for (phrase in phrases) {
            val phraseBtn = Button(this).apply {
                text = phrase
                textSize = 13.5f
                isAllCaps = false
                maxLines = 1
                setTextColor(palette.keyText)
                setPadding((9 * density).toInt(), 0, (9 * density).toInt(), 0)
                applyThickBoldText(this, strokeWidthDp = 0.75f)
                background = createKeyDrawable(palette.keyNormal, palette.keyNormalPressed, palette.strokeColor)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (32 * density).toInt()
                ).apply {
                    rightMargin = (5 * density).toInt()
                }
                setOnClickListener {
                    vibrate()
                    val ic = currentInputConnection
                    if (ic != null) {
                        pendingEVowel = false
                        ic.commitText(phrase, 1)
                    }
                }
            }
            quickPhrasesContainer.addView(phraseBtn)
        }

        phraseScroll.addView(quickPhrasesContainer)
        panel.addView(phraseScroll)
        return panel
    }

    private fun buildKeyboard(): View {
        val palette = paletteFor(currentTheme)
        val density = resources.displayMetrics.density

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(palette.keyboardBg)
            val bottomPad = (5 * density).toInt()
            setPadding(0, 0, 0, bottomPad)
        }

        clipboardBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding((7 * density).toInt(), (3 * density).toInt(), (7 * density).toInt(), (3 * density).toInt())
            gravity = Gravity.CENTER_VERTICAL
            visibility = View.GONE
        }

        clipboardText = TextView(this).apply {
            textSize = 12.5f
            setTextColor(Color.parseColor("#F1F5F9"))
            ellipsize = android.text.TextUtils.TruncateAt.END
            maxLines = 1
            applyThickBoldText(this, strokeWidthDp = 0.7f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                rightMargin = (5 * density).toInt()
            }
            setOnClickListener {
                vibrate()
                pasteClipboard()
            }
        }
        clipboardBar.addView(clipboardText)

        val makeMiniBtn = { txt: String, bgHex: String, onClick: () -> Unit ->
            Button(this).apply {
                text = txt
                textSize = 10.5f
                isAllCaps = false
                setTextColor(Color.WHITE)
                setPadding((5 * density).toInt(), 0, (5 * density).toInt(), 0)
                applyThickBoldText(this, strokeWidthDp = 0.65f)
                background = GradientDrawable().apply {
                    cornerRadius = 4 * density
                    setColor(Color.parseColor(bgHex))
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (25 * density).toInt()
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

        val showMyanmarTopCombined = (mode == Mode.LETTERS && currentLang == InputLang.MYANMAR)
        container.addView(
            buildTopToolbarRow(
                palette = palette,
                extraRightKeys = if (showMyanmarTopCombined) {
                    if (isShift) MyanmarLayout.topRightLettersShift else MyanmarLayout.topRightLetters
                } else {
                    emptyList()
                }
            )
        )

        quickPanelContainer = buildQuickPanel(palette)
        container.addView(quickPanelContainer)

        suggestionScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setPadding((5 * density).toInt(), (3 * density).toInt(), (5 * density).toInt(), 0)
            visibility = View.GONE
        }
        suggestionContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        suggestionScroll.addView(suggestionContainer)
        container.addView(suggestionScroll)
        updateSuggestions()

        when (mode) {
            Mode.LETTERS -> {
                when (currentLang) {
                    InputLang.MYANMAR -> {
                        val row2 = if (isShift) MyanmarLayout.lettersRow2Shift else MyanmarLayout.lettersRow2
                        val row3 = if (isShift) MyanmarLayout.lettersRow3Shift else MyanmarLayout.lettersRow3
                        val row4 = if (isShift) MyanmarLayout.lettersRow4Shift else MyanmarLayout.lettersRow4

                        container.addView(buildRow(row2, palette, trackLetters = true))
                        container.addView(buildRow(row3, palette, trackLetters = true))
                        container.addView(buildRow(shiftRow(row4), palette, trackLetters = true))
                        container.addView(buildRow(bottomRow(), palette))
                    }

                    InputLang.THAI -> {
                        val topRow = if (isShift) MyanmarLayout.thaiRow1Shift else MyanmarLayout.thaiNumbersRow1
                        val row2 = if (isShift) MyanmarLayout.thaiRow2Shift else MyanmarLayout.thaiRow1
                        val row3 = if (isShift) MyanmarLayout.thaiRow3Shift else MyanmarLayout.thaiRow2
                        val row4 = if (isShift) MyanmarLayout.thaiRow4Shift else MyanmarLayout.thaiRow3

                        container.addView(buildRow(topRow, palette, trackLetters = true))
                        container.addView(buildRow(row2, palette, trackLetters = true))
                        container.addView(buildRow(row3, palette, trackLetters = true))
                        container.addView(buildRow(shiftRow(row4), palette, trackLetters = true))
                        container.addView(buildRow(bottomRow(), palette))
                    }

                    InputLang.ENGLISH -> {
                        val row1 = if (isShift) MyanmarLayout.englishRow1Shift else MyanmarLayout.englishRow1
                        val row2 = if (isShift) MyanmarLayout.englishRow2Shift else MyanmarLayout.englishRow2
                        val row3 = if (isShift) MyanmarLayout.englishRow3Shift else MyanmarLayout.englishRow3

                        container.addView(buildRow(row1, palette, trackLetters = true))
                        container.addView(buildRow(row2, palette, trackLetters = true))
                        container.addView(buildRow(shiftRow(row3), palette, trackLetters = true))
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

    private fun buildTopToolbarRow(
        palette: ThemePalette,
        extraRightKeys: List<KeyModel> = emptyList()
    ): LinearLayout {
        val density = resources.displayMetrics.density
        val rowPaddingPx = (2.5f * density).toInt().coerceAtLeast(1)
        val keyHeightPx = (39 * density).toInt()
        val marginPx = (1.5f * density).toInt().coerceAtLeast(1)
        val horizontalPad = (1 * density).toInt()

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(rowPaddingPx, rowPaddingPx, rowPaddingPx, 0)
        }

        val isThaiVoice = voiceLanguage.startsWith("th", ignoreCase = true)
        val isEngVoice = voiceLanguage.startsWith("en", ignoreCase = true)

        if (isListening) {
            val stopText = when {
                isThaiVoice -> "⏹ หยุด"
                isEngVoice -> "⏹ Stop"
                else -> "⏹ ရပ်မည်"
            }
            val sendText = when {
                isThaiVoice -> "➤ ส่ง"
                isEngVoice -> "➤ Send"
                else -> "➤ ပို့မည်"
            }
            return buildRow(
                listOf(
                    KeyModel(stopText, action = KeyAction.VOICE, flexWeight = 1.5f),
                    KeyModel(sendText, action = KeyAction.SEND, flexWeight = 1.5f)
                ),
                palette,
                customHeightDp = 39,
                customTextSize = 12.5f
            )
        }

        val hasExtraKeys = extraRightKeys.isNotEmpty()
        val voiceLabel = if (hasExtraKeys) "🎙️" else when {
            isThaiVoice -> "🎙️ ไทย"
            isEngVoice -> "🎙️ Eng"
            else -> "🎙️ မြန်မာ"
        }

        val translateLabel = if (hasExtraKeys) "🌍" else when {
            isThaiVoice -> when (translateTarget) {
                "my" -> "🌍 แปลพม่า"
                "en" -> "🌍 แปล Eng"
                else -> "🌍 แปลไทย"
            }
            isEngVoice -> when (translateTarget) {
                "th" -> "🌍 To Thai"
                "my" -> "🌍 To MM"
                else -> "🌍 To EN"
            }
            else -> when (translateTarget) {
                "th" -> "🌍 ထိုင်းပြန်"
                "en" -> "🌍 Engပြန်"
                else -> "🌍 မြန်မာပြန်"
            }
        }

        val quickLabel = if (hasExtraKeys) {
            if (isQuickPanelOpen) "✕" else "⚡"
        } else if (isQuickPanelOpen) {
            if (isThaiVoice) "⚡ ปิด" else "⚡ ပိတ်"
        } else {
            if (isThaiVoice) "⚡ ด่วน" else "⚡ အမြန်"
        }

        val cleanLabel = if (hasExtraKeys) "✨" else if (isThaiVoice) "✨ จัด" else "✨ ညှိ"
        val emojiLabel = "😊"

        val toolWeight = if (hasExtraKeys) 0.92f else 1.1f
        val items = listOf(
            Triple(voiceLabel, toolWeight) {
                toggleVoiceListening()
            },
            Triple(translateLabel, toolWeight) {
                performTranslate()
            },
            Triple(quickLabel, toolWeight) {
                isQuickPanelOpen = !isQuickPanelOpen
                refresh()
            },
            Triple(cleanLabel, if (hasExtraKeys) 0.85f else 0.9f) {
                cleanCurrentText()
            },
            Triple(emojiLabel, if (hasExtraKeys) 0.85f else 0.8f) {
                pendingEVowel = false
                mode = if (mode == Mode.EMOJI) Mode.LETTERS else Mode.EMOJI
                refresh()
            }
        )

        items.forEachIndexed { idx, (label, weight, action) ->
            val isQuickBtn = idx == 2
            val btn = Button(this).apply {
                text = label
                textSize = if (hasExtraKeys) 13.5f else 12.5f
                isAllCaps = false
                maxLines = 1
                ellipsize = null
                setPadding(horizontalPad, 0, horizontalPad, 0)
                applyThickBoldText(this, strokeWidthDp = 0.8f)
                background = if (isQuickBtn && isQuickPanelOpen) {
                    createKeyDrawable(Color.parseColor("#0284C7"), Color.parseColor("#0369A1"), Color.parseColor("#38BDF8"))
                } else {
                    createKeyDrawable(palette.keySpecial, palette.keySpecialPressed, palette.strokeColor)
                }
                setTextColor(if (isQuickBtn && isQuickPanelOpen) Color.WHITE else palette.keySpecialText)
                layoutParams = LinearLayout.LayoutParams(0, keyHeightPx, weight).apply {
                    setMargins(marginPx, marginPx, marginPx, marginPx)
                }
                setOnClickListener {
                    vibrate()
                    action()
                }
                if (idx == 0) {
                    setOnLongClickListener {
                        vibrate()
                        cycleVoiceLanguage()
                        true
                    }
                } else if (idx == 1) {
                    setOnLongClickListener {
                        vibrate()
                        cycleTranslateTarget()
                        true
                    }
                }
            }
            row.addView(btn)
        }

        for (key in extraRightKeys) {
            val btn = Button(this).apply {
                text = key.label
                textSize = 21f
                isAllCaps = false
                maxLines = 1
                ellipsize = null
                setPadding(horizontalPad, 0, horizontalPad, 0)
                applyThickBoldText(this, strokeWidthDp = 1.1f)
                background = createKeyDrawable(palette.keyNormal, palette.keyNormalPressed, palette.strokeColor)
                setTextColor(palette.keyText)
                layoutParams = LinearLayout.LayoutParams(0, keyHeightPx, 1f).apply {
                    setMargins(marginPx, marginPx, marginPx, marginPx)
                }
                setOnClickListener {
                    vibrate()
                    onKey(key)
                }
            }
            row.addView(btn)
        }

        return row
    }

    private fun translateClipboard() {
        if (lastClipboardContent.isBlank()) return
        Toast.makeText(this, "ဘာသာပြန်နေပါသည်...", Toast.LENGTH_SHORT).show()
        backgroundExecutor.execute {
            val target = detectSmartTargetLang(lastClipboardContent, translateTarget)
            val translated = translateText(lastClipboardContent, target)
            mainHandler.post {
                if (!translated.isNullOrBlank()) {
                    latestTranslatedClipboard = translated
                    showClipboardBar("🌐 $translated")
                } else {
                    Toast.makeText(this, "ဘာသာပြန်မရပါ", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun speakClipboard() {
        val textToSpeak = if (latestTranslatedClipboard.isNotBlank()) latestTranslatedClipboard else lastClipboardContent
        if (textToSpeak.isBlank()) return
        if (!isTtsReady || textToSpeech == null) {
            Toast.makeText(this, "အသံစနစ် မအားသေးပါ", Toast.LENGTH_SHORT).show()
            return
        }
        backgroundExecutor.execute {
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
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun pasteClipboard() {
        val ic = currentInputConnection ?: return
        val textToPaste = if (latestTranslatedClipboard.isNotBlank()) latestTranslatedClipboard else lastClipboardContent
        if (textToPaste.isNotEmpty()) {
            ic.commitText(textToPaste, 1)
            mainHandler.post { updateSuggestions() }
        }
    }

    private fun shiftRow(row: List<KeyModel>): List<KeyModel> {
        val shiftLabel = if (isShift) "⬆" else "⇧"
        val shiftKey = KeyModel(shiftLabel, action = KeyAction.SHIFT, flexWeight = 1.6f)
        val backspaceKey = KeyModel("⌫", action = KeyAction.BACKSPACE, flexWeight = 1.6f)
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
        flexWeight = 1.35f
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
            KeyModel("123", action = KeyAction.SWITCH_TO_NUMBERS, flexWeight = 1.45f)
        else
            KeyModel("ABC", action = KeyAction.SWITCH_TO_LETTERS, flexWeight = 1.45f)

        val keys = mutableListOf(numKey)
        if (mode == Mode.LETTERS) {
            keys.add(langKey())
        }
        keys.add(KeyModel(",", output = ",", flexWeight = 0.95f))
        keys.add(KeyModel("Space", output = " ", action = KeyAction.SPACE, flexWeight = 4.3f))
        keys.add(KeyModel(".", output = ".", flexWeight = 0.95f))
        keys.add(KeyModel("⏎", action = KeyAction.ENTER, flexWeight = 1.65f))
        return keys
    }

    private fun buildRow(
        keys: List<KeyModel>,
        palette: ThemePalette,
        customHeightDp: Int = 40,
        customTextSize: Float? = null,
        trackLetters: Boolean = false
    ): LinearLayout {
        val density = resources.displayMetrics.density
        val rowPaddingPx = (2 * density).toInt().coerceAtLeast(1)
        val keyHeightPx = (customHeightDp * density).toInt()
        val marginPx = (1.5f * density).toInt().coerceAtLeast(1)
        val horizontalPad = (1 * density).toInt()

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(rowPaddingPx, rowPaddingPx, rowPaddingPx, 0)
        }

        for (key in keys) {
            val isSpecial = key.action != KeyAction.NONE
            val isStopOrSend = isListening && (key.action == KeyAction.VOICE || key.action == KeyAction.SEND)
            val isMultiCharMyanmar = key.action == KeyAction.NONE && key.label.length > 1
            val isSingleCharKey = key.label.length == 1 && key.action == KeyAction.NONE
            val isEnterKey = key.action == KeyAction.ENTER
            val isShiftKey = key.action == KeyAction.SHIFT

            val displayLabel = if (trackLetters && currentLang == InputLang.ENGLISH && key.action == KeyAction.NONE) {
                val base = key.output.ifEmpty { key.label }
                if (isShift) base.uppercase() else base.lowercase()
            } else {
                key.label
            }

            val btn = Button(this).apply {
                text = displayLabel
                textSize = customTextSize ?: when {
                    isShiftKey -> 17f
                    isEnterKey -> 17f
                    isSingleCharKey -> 21f
                    isMultiCharMyanmar -> 14.5f
                    else -> 13.5f
                }
                isAllCaps = false
                maxLines = 1
                ellipsize = null
                setPadding(horizontalPad, 0, horizontalPad, 0)

                val strokeDp = when {
                    isShiftKey -> 1.0f
                    isEnterKey -> 1.0f
                    isSingleCharKey -> 1.1f
                    isMultiCharMyanmar -> 0.9f
                    else -> 0.8f
                }
                applyThickBoldText(this, strokeWidthDp = strokeDp)

                background = when {
                    key.action == KeyAction.VOICE && isListening ->
                        createKeyDrawable(Color.parseColor("#991B1B"), Color.parseColor("#7F1D1D"), Color.parseColor("#B91C1C"))
                    key.action == KeyAction.SEND && isListening ->
                        createKeyDrawable(Color.parseColor("#047857"), Color.parseColor("#065F46"), Color.parseColor("#059669"))
                    isShiftKey ->
                        createKeyDrawable(Color.parseColor("#334155"), Color.parseColor("#475569"), Color.parseColor("#94A3B8"))
                    isEnterKey ->
                        createKeyDrawable(Color.parseColor("#0284C7"), Color.parseColor("#0369A1"), Color.parseColor("#38BDF8"))
                    isSpecial ->
                        createKeyDrawable(palette.keySpecial, palette.keySpecialPressed, palette.strokeColor)
                    else ->
                        createKeyDrawable(palette.keyNormal, palette.keyNormalPressed, palette.strokeColor)
                }
                setTextColor(
                    when {
                        isStopOrSend || isEnterKey || isShiftKey -> Color.WHITE
                        isSpecial -> palette.keySpecialText
                        else -> palette.keyText
                    }
                )
            }

            if (isShiftKey) {
                shiftButtonRef = btn
            } else if (trackLetters && key.action == KeyAction.NONE) {
                letterButtons.add(btn to key)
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
                            pendingEVowel = false
                            currentInputConnection?.deleteSurroundingText(1, 0)
                            mainHandler.post { updateSuggestions() }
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

            if (key.label == "်" && key.action == KeyAction.NONE) {
                btn.setOnLongClickListener {
                    vibrate()
                    commitMyanmarChar("\u1039")
                    mainHandler.post { updateSuggestions() }
                    true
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

            if (key.action == KeyAction.SPACE) {
                btn.setOnLongClickListener {
                    vibrate()
                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.showInputMethodPicker()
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
            vibrator?.vibrate(12)
        } catch (_: Exception) {
        }
    }

    private fun commitMyanmarChar(rawChar: String) {
        val ic = currentInputConnection ?: return

        if (rawChar == "ေ" || rawChar == "\u1031") {
            ic.commitText("\u1031", 1)
            pendingEVowel = (eVowelMode != "E_FIRST")
            return
        }

        if (pendingEVowel && eVowelMode != "E_FIRST" && rawChar.matches(CONSONANT_REGEX)) {
            val prev1 = ic.getTextBeforeCursor(1, 0)?.toString() ?: ""
            pendingEVowel = false
            if (prev1 == "\u1031") {
                ic.deleteSurroundingText(1, 0)
                ic.commitText(rawChar + "\u1031", 1)
                return
            }
        }

        pendingEVowel = false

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
            KeyAction.BACKSPACE -> {
                pendingEVowel = false
                ic.deleteSurroundingText(1, 0)
                mainHandler.post { updateSuggestions() }
            }

            KeyAction.SHIFT -> {
                isShift = !isShift
                updateShiftVisualFast()
            }

            KeyAction.SPACE -> {
                pendingEVowel = false
                ic.commitText(" ", 1)
                mainHandler.post { updateSuggestions() }
            }

            KeyAction.ENTER -> {
                pendingEVowel = false
                val editorAction = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
                    ?: EditorInfo.IME_ACTION_NONE
                if (editorAction != EditorInfo.IME_ACTION_NONE && editorAction != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    ic.performEditorAction(editorAction)
                } else {
                    ic.commitText("\n", 1)
                }
                mainHandler.post { updateSuggestions() }
            }

            KeyAction.SWITCH_TO_NUMBERS -> {
                pendingEVowel = false
                mode = Mode.NUMBERS
                refresh()
            }

            KeyAction.SWITCH_TO_SYMBOLS -> {
                pendingEVowel = false
                mode = Mode.SYMBOLS
                refresh()
            }

            KeyAction.SWITCH_TO_LETTERS -> {
                pendingEVowel = false
                mode = Mode.LETTERS
                refresh()
            }

            KeyAction.SWITCH_TO_EMOJI -> {
                pendingEVowel = false
                mode = if (mode == Mode.EMOJI) Mode.LETTERS else Mode.EMOJI
                refresh()
            }

            KeyAction.SWITCH_LANGUAGE -> {
                pendingEVowel = false
                cycleInputLanguage()
            }

            KeyAction.VOICE -> toggleVoiceListening()

            KeyAction.TRANSLATE -> performTranslate()

            KeyAction.SWITCH_KEYBOARD -> {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            }

            KeyAction.SEND -> {
                pendingEVowel = false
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
                    pendingEVowel = false
                    ic.commitText(output, 1)
                }

                if (isShift && !isEng) {
                    isShift = false
                    updateShiftVisualFast()
                } else {
                    mainHandler.post { updateSuggestions() }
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
            "th" -> "ထိုင်းဘာသာ (Thai)"
            "en" -> "အင်္ဂလိပ်ဘာသာ (English)"
            else -> "မြန်မာဘာသာ (Myanmar)"
        }
        Toast.makeText(this, "ဘာသာပြန်ပစ်မှတ်: $label", Toast.LENGTH_SHORT).show()
        refresh()
    }

    private fun performTranslate() {
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(2000, 0)?.toString() ?: ""
        val textToTranslate = before.trim()

        if (textToTranslate.isBlank()) {
            Toast.makeText(this, "ဘာသာပြန်ဖို့ စာအရင်ရိုက်ပါဦး", Toast.LENGTH_SHORT).show()
            return
        }

        val resolvedTarget = detectSmartTargetLang(textToTranslate, translateTarget)
        val targetName = when (resolvedTarget) {
            "th" -> "ထိုင်း"
            "my" -> "မြန်မာ"
            else -> "English"
        }
        Toast.makeText(this, "$targetName ဘာသာသို့ ပြန်နေသည်...", Toast.LENGTH_SHORT).show()

        val beforeLen = before.length

        backgroundExecutor.execute {
            val translated = translateText(textToTranslate, resolvedTarget)
            mainHandler.post {
                val liveIc = currentInputConnection ?: return@post
                if (!translated.isNullOrBlank()) {
                    liveIc.beginBatchEdit()
                    liveIc.finishComposingText()
                    liveIc.deleteSurroundingText(beforeLen, 0)
                    liveIc.commitText(translated, 1)
                    liveIc.endBatchEdit()
                    updateSuggestions()
                } else {
                    Toast.makeText(
                        this,
                        "ဘာသာပြန်မရပါ။ အင်တာနက် သို့မဟုတ် ဘာသာစကားကို ထပ်စမ်းပါ။",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun detectSmartTargetLang(text: String, configuredTarget: String): String {
        val hasMyanmar = text.any { it in '\u1000'..'\u109F' }
        val hasThai = text.any { it in '\u0E00'..'\u0E7F' }

        return when {
            hasMyanmar -> "th"
            hasThai -> "my"
            else -> configuredTarget
        }
    }

    private fun translateText(text: String, targetLang: String): String? {
        val encoded = try {
            URLEncoder.encode(text, "UTF-8")
        } catch (_: Exception) {
            return null
        }

        val googleEndpoints = listOf(
            "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=$targetLang&dt=t&q=$encoded",
            "https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl=auto&tl=$targetLang&q=$encoded"
        )

        for (urlStr in googleEndpoints) {
            var conn: HttpURLConnection? = null
            try {
                val url = URL(urlStr)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 7000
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

        val sourceLang = when {
            text.any { it in '\u1000'..'\u109F' } -> "my"
            text.any { it in '\u0E00'..'\u0E7F' } -> "th"
            else -> "en"
        }
        if (sourceLang != targetLang) {
            var conn: HttpURLConnection? = null
            try {
                val fallbackUrl = "https://api.mymemory.translated.net/get?q=$encoded&langpair=$sourceLang|$targetLang"
                val url = URL(fallbackUrl)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 7000
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Android)")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val translated = json.optJSONObject("responseData")?.optString("translatedText", "")?.trim()
                if (!translated.isNullOrBlank() && !translated.equals("INVALID LANGUAGE PAIR", ignoreCase = true)) {
                    return translated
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
                val piece = part.optString(0, "")
                if (piece != "null") {
                    sb.append(piece)
                }
            }
            sb.toString().trim().ifBlank { null }
        } catch (_: Exception) {
            try {
                val root = JSONArray(responseText)
                val first = root.optString(0, "").trim()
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
        val micGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!micGranted) {
            Toast.makeText(
                this,
                "မိုက်ခရိုဖုန်းခွင့်ပြုချက် လိုအပ်ပါသည်။ Settings app ထဲတွင် ENABLE VOICE TYPING ကို နှိပ်ပေးပါ။",
                Toast.LENGTH_LONG
            ).show()
            try {
                val intent = Intent(this, SettingsActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(intent)
            } catch (_: Exception) {
            }
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "ဒီဖုန်းမှာ Google Speech / အသံဖမ်းစနစ် မရှိပါ", Toast.LENGTH_SHORT).show()
            return
        }

        isListening = true
        hasCommittedVoiceResult = false
        refresh()
        Toast.makeText(this, "စကားပြောပါ... 🎙️", Toast.LENGTH_SHORT).show()
        launchRecognition()
    }

    private fun stopVoiceListening() {
        isListening = false
        mainHandler.removeCallbacksAndMessages(null)
        try {
            currentInputConnection?.finishComposingText()
        } catch (_: Exception) {
        }
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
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
        hasCommittedVoiceResult = false

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLanguage)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, voiceLanguage)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
            }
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
                        mainHandler.postDelayed({
                            if (isListening) launchRecognition()
                        }, 300)
                    }

                    else -> {
                        mainHandler.postDelayed({
                            if (isListening) launchRecognition()
                        }, 1000)
                    }
                }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull()?.trim()
                val ic = currentInputConnection
                if (!text.isNullOrBlank() && ic != null) {
                    ic.finishComposingText()
                    ic.commitText("$text ", 1)
                    hasCommittedVoiceResult = true
                    mainHandler.post { updateSuggestions() }
                }
                if (isListening) {
                    mainHandler.postDelayed({
                        if (isListening) launchRecognition()
                    }, 300)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                if (!isListening || hasCommittedVoiceResult) return
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull()?.trim()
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
        } catch (_: Exception) {
        }
        try {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        } catch (_: Exception) {
        }
        backgroundExecutor.shutdown()
        instance = null
    }
}
