package com.myanmar.keyboard

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class SettingsActivity : AppCompatActivity() {

    companion object {
        const val PREFS_NAME = "myanmar_keyboard_prefs"
        const val KEY_THEME = "pref_theme"
        const val KEY_DEFAULT_LANG = "pref_default_lang"
        const val KEY_VOICE_LANG = "pref_voice_lang"
        const val KEY_TRANSLATE_TARGET = "pref_translate_target"
        const val KEY_E_VOWEL_MODE = "pref_e_vowel_mode" // "STANDARD" or "E_FIRST"
        const val KEY_BG_IMAGE_URI = "bg_image_uri"
        private const val recordAudioRequestCode = 3001
    }

    private lateinit var adContainer: FrameLayout
    private lateinit var statusTextView: TextView

    // Gallery မှ ပုံရွေးချယ်ရန် Launcher
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri: Uri? = result.data?.data
            if (imageUri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        imageUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {}

                prefs().edit().putString(KEY_BG_IMAGE_URI, imageUri.toString()).apply()
                Toast.makeText(this, "ကီးဘုတ်နောက်ခံပုံ ပြောင်းလဲပြီးပါပြီ 🎨", Toast.LENGTH_SHORT).show()
                MyanmarKeyboardService.refreshExternal()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadAndApplySettingsToService()
        setContentView(buildScreenView())
        updateKeyboardStatus()
    }

    override fun onResume() {
        super.onResume()
        updateKeyboardStatus()
    }

    private fun prefs() = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun loadAndApplySettingsToService() {
        val p = prefs()
        val themeName = p.getString(KEY_THEME, MyanmarKeyboardService.KeyboardTheme.CLASSIC_DARK.name)
        val theme = try {
            MyanmarKeyboardService.KeyboardTheme.valueOf(
                themeName ?: MyanmarKeyboardService.KeyboardTheme.CLASSIC_DARK.name
            )
        } catch (_: Exception) {
            MyanmarKeyboardService.KeyboardTheme.CLASSIC_DARK
        }

        MyanmarKeyboardService.currentTheme = theme
        MyanmarKeyboardService.voiceLanguage = p.getString(KEY_VOICE_LANG, "my-MM") ?: "my-MM"
        MyanmarKeyboardService.translateTarget = p.getString(KEY_TRANSLATE_TARGET, "th") ?: "th"
        MyanmarKeyboardService.eVowelMode = p.getString(KEY_E_VOWEL_MODE, "STANDARD") ?: "STANDARD"

        val defaultLang = p.getString(KEY_DEFAULT_LANG, "MYANMAR") ?: "MYANMAR"
        MyanmarKeyboardService.setDefaultInputLanguage(defaultLang)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun primaryButtonDrawable(bgHex: String = "#1D6FE8"): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(8).toFloat()
            setColor(Color.parseColor(bgHex))
        }
    }

    private fun optionButtonDrawable(selected: Boolean): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(8).toFloat()
            setColor(Color.parseColor(if (selected) "#1D6FE8" else "#EEF2F7"))
            setStroke(
                dp(1),
                Color.parseColor(if (selected) "#1D6FE8" else "#CBD5E1")
            )
        }
    }

    private fun cardDrawable(): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(12).toFloat()
            setColor(Color.parseColor("#FFFFFF"))
            setStroke(dp(1), Color.parseColor("#E2E8F0"))
        }
    }

    private fun buildScreenView(): View {
        val rootContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F8FAFC"))
        }

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            setPadding(dp(16), dp(20), dp(16), dp(16))
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(TextView(this).apply {
            text = "မြန်မာကီးဘုတ်"
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#0F172A"))
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(8))
        })

        content.addView(TextView(this).apply {
            text = "၁။ Enable Keyboard ကိုနှိပ်ပြီး ဒီ Keyboard ကို On ဖွင့်ပါ။\n" +
                "၂။ Switch Keyboard ကိုနှိပ်ပြီး မြန်မာကီးဘုတ်ကို ရွေးချယ်ပါ။"
            textSize = 14f
            setTextColor(Color.parseColor("#475569"))
            gravity = Gravity.CENTER
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(dp(8), 0, dp(8), dp(16))
        })

        content.addView(makeActionButton("ENABLE KEYBOARD (SETTINGS ဖွင့်ရန်)") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })

        content.addView(makeActionButton("SWITCH TO MYANMAR KEYBOARD") {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })

        content.addView(makeActionButton("ENABLE VOICE TYPING  🎙️") {
            requestVoicePermission()
        })

        statusTextView = TextView(this).apply {
            textSize = 12.5f
            setTextColor(Color.parseColor("#334155"))
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(14))
        }
        content.addView(statusTextView)

        // Wallpaper Card
        content.addView(buildWallpaperCard())
        content.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(12))
        })

        content.addView(buildSettingsCard())

        scrollView.addView(content)
        rootContainer.addView(scrollView)

        // Future AdMob Banner Container (ready for ads later)
        adContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(54)
            )
            setBackgroundColor(Color.parseColor("#F1F5F9"))
        }
        rootContainer.addView(adContainer)

        return rootContainer
    }

    private fun makeActionButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = true
            setTextColor(Color.WHITE)
            background = primaryButtonDrawable()
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply {
                bottomMargin = dp(10)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun buildWallpaperCard(): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardDrawable()
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        card.addView(TextView(this).apply {
            text = "ကီးဘုတ်နောက်ခံပုံ (Custom Keyboard Wallpaper)"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#0F172A"))
            setPadding(0, 0, 0, dp(6))
        })

        card.addView(TextView(this).apply {
            text = "ဖုန်းထဲက ကိုယ်နှစ်သက်တဲ့ ဓာတ်ပုံကို ကီးဘုတ်နောက်ခံအဖြစ် ထားရှိနိုင်ပါတယ်"
            textSize = 12.5f
            setTextColor(Color.parseColor("#64748B"))
            setPadding(0, 0, 0, dp(12))
        })

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val btnPick = Button(this).apply {
            text = "🖼️ ပုံရွေးမည် (Gallery)"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = primaryButtonDrawable("#0284C7")
            setPadding(dp(14), 0, dp(14), 0)
            layoutParams = LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                rightMargin = dp(8)
            }
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "image/*"
                    addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                pickImageLauncher.launch(intent)
            }
        }

        val btnReset = Button(this).apply {
            text = "🔄 မူလအတိုင်း ပြန်ထားရန်"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#475569"))
            background = optionButtonDrawable(false)
            setPadding(dp(14), 0, dp(14), 0)
            layoutParams = LinearLayout.LayoutParams(0, dp(44), 1f)
            setOnClickListener {
                prefs().edit().remove(KEY_BG_IMAGE_URI).apply()
                Toast.makeText(this@SettingsActivity, "နောက်ခံပုံကို မူလအတိုင်း ပြန်ထားပြီးပါပြီ", Toast.LENGTH_SHORT).show()
                MyanmarKeyboardService.refreshExternal()
            }
        }

        btnRow.addView(btnPick)
        btnRow.addView(btnReset)
        card.addView(btnRow)

        return card
    }

    private fun buildSettingsCard(): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardDrawable()
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        card.addView(TextView(this).apply {
            text = "အတွင်းပိုင်း ဆက်တင်များ (Internal Settings)"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#0F172A"))
            setPadding(0, 0, 0, dp(10))
        })

        val currentTheme = prefs().getString(
            KEY_THEME,
            MyanmarKeyboardService.KeyboardTheme.CLASSIC_DARK.name
        ) ?: MyanmarKeyboardService.KeyboardTheme.CLASSIC_DARK.name

        card.addView(sectionLabel("ကီးဘုတ် အရောင်သွေး (Theme)"))
        card.addView(makeChoiceRow(
            options = listOf(
                "CLASSIC_DARK" to "Classic Dark",
                "MYANMAR_GOLD" to "Myanmar Gold",
                "THAI_BLUE" to "Thai Blue"
            ),
            selectedKey = currentTheme
        ) { selected ->
            prefs().edit().putString(KEY_THEME, selected).apply()
            val themeEnum = try {
                MyanmarKeyboardService.KeyboardTheme.valueOf(selected)
            } catch (_: Exception) {
                MyanmarKeyboardService.KeyboardTheme.CLASSIC_DARK
            }
            MyanmarKeyboardService.applyTheme(themeEnum)
            Toast.makeText(this, "Theme ပြောင်းပြီးပါပြီ", Toast.LENGTH_SHORT).show()
            recreate()
        })

        val currentLang = prefs().getString(KEY_DEFAULT_LANG, "MYANMAR") ?: "MYANMAR"
        card.addView(sectionLabel("စတင်အသုံးပြုမည့် ဘာသာစကား"))
        card.addView(makeChoiceRow(
            options = listOf(
                "MYANMAR" to "🇲🇲 မြန်မာ",
                "THAI" to "🇹🇭 ไทย",
                "ENGLISH" to "🇺🇸 English"
            ),
            selectedKey = currentLang
        ) { selected ->
            prefs().edit().putString(KEY_DEFAULT_LANG, selected).apply()
            MyanmarKeyboardService.setDefaultInputLanguage(selected)
            Toast.makeText(this, "ဘာသာစကား ဆက်တင် သိမ်းပြီးပါပြီ", Toast.LENGTH_SHORT).show()
            recreate()
        })

        val currentVoice = prefs().getString(KEY_VOICE_LANG, "my-MM") ?: "my-MM"
        card.addView(sectionLabel("အသံရိုက် ဘာသာစကား (Voice)"))
        card.addView(makeChoiceRow(
            options = listOf(
                "my-MM" to "🎙️ 🇲🇲 မြန်မာ",
                "th-TH" to "🎙️ 🇹🇭 ไทย",
                "en-US" to "🎙️ 🇺🇸 Eng"
            ),
            selectedKey = currentVoice
        ) { selected ->
            prefs().edit().putString(KEY_VOICE_LANG, selected).apply()
            MyanmarKeyboardService.voiceLanguage = selected
            MyanmarKeyboardService.refreshExternal()
            Toast.makeText(this, "အသံဘာသာစကား သိမ်းပြီးပါပြီ", Toast.LENGTH_SHORT).show()
            recreate()
        })

        val currentTranslate = prefs().getString(KEY_TRANSLATE_TARGET, "th") ?: "th"
        card.addView(sectionLabel("ဘာသာပြန် ရည်မှန်းချက် (Translate)"))
        card.addView(makeChoiceRow(
            options = listOf(
                "th" to "🌍 ထိုင်းပြန်",
                "my" to "🌍 မြန်မာပြန်",
                "en" to "🌍 Engပြန်"
            ),
            selectedKey = currentTranslate
        ) { selected ->
            prefs().edit().putString(KEY_TRANSLATE_TARGET, selected).apply()
            MyanmarKeyboardService.translateTarget = selected
            MyanmarKeyboardService.refreshExternal()
            Toast.makeText(this, "ဘာသာပြန် ဆက်တင် သိမ်းပြီးပါပြီ", Toast.LENGTH_SHORT).show()
            recreate()
        })

        val currentEMode = prefs().getString(KEY_E_VOWEL_MODE, "STANDARD") ?: "STANDARD"
        card.addView(sectionLabel("မြန်မာ သဝေထိုး (ေ) ရိုက်နည်းစနစ်"))
        card.addView(makeChoiceRow(
            options = listOf(
                "STANDARD" to "ဗျည်း + ေ (Unicode)",
                "E_FIRST" to "ေ + ဗျည်း"
            ),
            selectedKey = currentEMode
        ) { selected ->
            prefs().edit().putString(KEY_E_VOWEL_MODE, selected).apply()
            MyanmarKeyboardService.eVowelMode = selected
            Toast.makeText(this, "ေ ရိုက်နည်းစနစ် ပြောင်းပြီးပါပြီ", Toast.LENGTH_SHORT).show()
            recreate()
        })

        return card
    }

    private fun sectionLabel(title: String): TextView {
        return TextView(this).apply {
            text = title
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#334155"))
            setPadding(0, dp(8), 0, dp(6))
        }
    }

    private fun makeChoiceRow(
        options: List<Pair<String, String>>,
        selectedKey: String,
        onSelect: (String) -> Unit
    ): HorizontalScrollView {
        val scroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(4)
            }
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        for ((key, label) in options) {
            val isSelected = key == selectedKey
            val btn = Button(this).apply {
                text = label
                textSize = 12.5f
                isAllCaps = false
                setTextColor(Color.parseColor(if (isSelected) "#FFFFFF" else "#1E293B"))
                background = optionButtonDrawable(isSelected)
                setPadding(dp(12), dp(8), dp(12), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    dp(40)
                ).apply {
                    rightMargin = dp(8)
                }
                setOnClickListener { onSelect(key) }
            }
            row.addView(btn)
        }

        scroll.addView(row)
        return scroll
    }

    private fun updateKeyboardStatus() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val enabledIds = imm.enabledInputMethodList.map { it.id }
        val isEnabled = enabledIds.any { it.startsWith(packageName) }
        val currentIme = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        ) ?: ""
        val isSelected = currentIme.startsWith(packageName)

        val micGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        statusTextView.text =
            "Enabled: ${if (isEnabled) "Yes" else "No"}  |  Selected: ${if (isSelected) "Yes" else "No"}  \vert{}  Mic: ${if (micGranted) "Granted" else "Off"}"
    }

    private fun requestVoicePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(this, "Voice Typing ဖွင့်ပြီးသားပါ", Toast.LENGTH_SHORT).show()
            updateKeyboardStatus()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                recordAudioRequestCode
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == recordAudioRequestCode) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Voice Typing ဖွင့်ပြီးပါပြီ 🎤", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "ခွင့်ပြုချက် မရရှိပါ", Toast.LENGTH_SHORT).show()
            }
            updateKeyboardStatus()
        }
    }
}
