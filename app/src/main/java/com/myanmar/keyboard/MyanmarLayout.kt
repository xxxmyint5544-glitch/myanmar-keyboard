package com.myanmar.keyboard

enum class KeyAction {
    NONE,
    BACKSPACE,
    SHIFT,
    SPACE,
    ENTER,
    SWITCH_TO_NUMBERS,
    SWITCH_TO_SYMBOLS,
    SWITCH_TO_LETTERS,
    SWITCH_TO_EMOJI,
    SWITCH_LANGUAGE,
    VOICE,
    TRANSLATE,
    SWITCH_KEYBOARD,
    SEND
}

data class KeyModel(
    val label: String,
    val output: String = "",
    val action: KeyAction = KeyAction.NONE,
    val flexWeight: Float = 1f
)

object MyanmarLayout {

    // Top-right 5 Myanmar keys sitting alongside the 5 toolbar buttons (10-item top row)
    val topRightLetters: List<KeyModel> = listOf("ဏ", "ရ", "ဂ", "ဝ", "ဟ")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val topRightLettersShift: List<KeyModel> = listOf("ဍ", "ဎ", "ဃ", "ဝ", "ဟ")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    // 10-key main row: ဆ တ န မ အ ပ က င သ စ
    val lettersRow2: List<KeyModel> = listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val lettersRow2Shift: List<KeyModel> = listOf("ဈ", "ဌ", "ဏ", "မ", "အ", "ဖ", "ခ", "င်", "ဿ", "ဇ")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    // Supporting vowel / medial / tone row
    val lettersRow3: List<KeyModel> = listOf("ေ", "ျ", "ိ", "ီ", "ု", "ူ", "ါ", "ာ", "်", "း")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val lettersRow3Shift: List<KeyModel> = listOf("ဲ", "ြ", "ွ", "ှ", "ံ", "့", "ေါ", "ော်", "ို", "။")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    // Bottom letter row (wrapped with Shift on left and Backspace on right in MyanmarKeyboardService)
    val lettersRow4: List<KeyModel> = listOf("ထ", "ဒ", "ဓ", "လ", "ဘ", "ည", "ယ", "ဥ")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val lettersRow4Shift: List<KeyModel> = listOf("ထ", "ဒ", "ဓ", "ဠ", "ဗ", "ဉ", "ယ", "၍")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    // Thai layout
    val thaiNumbersRow1: List<KeyModel> = listOf("๑", "๒", "๓", "๔", "ู", "฿", "๕", "๖", "๗", "๘", "๙", "๐")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val thaiRow1: List<KeyModel> = listOf("ๆ", "ไ", "ำ", "พ", "ะ", "ร", "น", "ย", "บ", "ล", "ฃ")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val thaiRow2: List<KeyModel> = listOf("ฟ", "ห", "ก", "ด", "เ", "้", "่", "า", "ส", "ว", "ง")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val thaiRow3: List<KeyModel> = listOf("ผ", "ป", "แ", "อ", "ิ", "ื", "ท", "ม", "ใ", "ฝ")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val thaiRow1Shift: List<KeyModel> = listOf("+", "๑", "๒", "๓", "๔", "ู", "฿", "๕", "๖", "๗", "๘", "๙")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val thaiRow2Shift: List<KeyModel> = listOf("๐", "\"", "ฎ", "ฑ", "ธ", "ํ", "๊", "ณ", "ฯ", "ญ", "ฐ")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val thaiRow3Shift: List<KeyModel> = listOf("ฤ", "ฆ", "ฏ", "โ", "ฌ", "็", "๋", "ษ", "ศ", "ซ", ".")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val thaiRow4Shift: List<KeyModel> = listOf("(", ")", "ฉ", "ฮ", "ฺ", "์", "?", "ฒ", "ฬ", "ฦ")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    // English layout
    val englishRow1: List<KeyModel> = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val englishRow1Shift: List<KeyModel> = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val englishRow2: List<KeyModel> = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val englishRow2Shift: List<KeyModel> = listOf("A", "S", "D", "F", "G", "H", "J", "K", "L")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val englishRow3: List<KeyModel> = listOf("z", "x", "c", "v", "b", "n", "m")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val englishRow3Shift: List<KeyModel> = listOf("Z", "X", "C", "V", "B", "N", "M")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    // Numbers & Symbols
    val numbersRow1: List<KeyModel> = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val numbersRow2: List<KeyModel> = listOf("@", "#", "$", "%", "&", "-", "+", "(", ")")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val numbersRow3: List<KeyModel> = listOf("*", "\"", "'", ":", ";", "!", "?")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val symbolsRow1: List<KeyModel> = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "¶", "∆")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val symbolsRow2: List<KeyModel> = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val symbolsRow3: List<KeyModel> = listOf("\\", "©", "®", "™", "℅", "[", "]")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    // Emoji rows
    val emojiRow1: List<KeyModel> = listOf("😀", "😂", "🥰", "😍", "😘", "😊", "🙏", "👍")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val emojiRow2: List<KeyModel> = listOf("❤️", "💔", "🔥", "🎉", "😢", "😭", "😡", "🤔")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val emojiRow3: List<KeyModel> = listOf("🇲🇲", "🇹🇭", "🇺🇸", "🍚", "☕", "🚗", "🏠", "💼")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }

    val emojiRow4: List<KeyModel> = listOf("✨", "⚡", "☀️", "🌙", "⭐", "💯", "👌", "👋")
        .map { KeyModel(label = it, output = it, flexWeight = 1f) }
}
