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
    val flexWeight: Float = 1.0f
)

object MyanmarLayout {

    // --- ၁။ မြန်မာစာလုံး (ပုံမှန် Normal View) ---
    // စာလုံးအစုံအလင်၊ အစက်အပြောက် လုံးဝမပါဘဲ ပုဂံကီးဘုတ်အတိုင်း-
    val lettersRow1 = listOf(
        KeyModel("၁", "၁"), KeyModel("၂", "၂"), KeyModel("၃", "၃"), KeyModel("၄", "၄"), KeyModel("၅", "၅"),
        KeyModel("၆", "၆"), KeyModel("၇", "၇"), KeyModel("၈", "၈"), KeyModel("၉", "၉"), KeyModel("၀", "၀")
    )

    val lettersRow2 = listOf(
        KeyModel("ဆ", "ဆ"), KeyModel("တ", "တ"), KeyModel("န", "န"), KeyModel("မ", "မ"), KeyModel("အ", "အ"),
        KeyModel("ပ", "ပ"), KeyModel("က", "က"), KeyModel("င", "င"), KeyModel("သ", "သ"), KeyModel("စ", "စ"),
        KeyModel("ဟ", "ဟ")
    )

    val lettersRow3 = listOf(
        KeyModel("ေ", "ေ"), KeyModel("ဖ", "ဖ"), KeyModel("ရ", "ရ"), KeyModel("ြ", "ြ"), KeyModel("ျ", "ျ"),
        KeyModel("ု", "ု"), KeyModel("ိ", "ိ"), KeyModel("ီ", "ီ"), KeyModel("း", "း"), KeyModel("ဲ", "ဲ"),
        KeyModel("်", "်"), KeyModel("၏", "၏")
    )

    val lettersRow4 = listOf(
        KeyModel("ဖ", "ဖ"), KeyModel("ထ", "ထ"), KeyModel("ခ", "ခ"), KeyModel("လ", "လ"), KeyModel("ဘ", "ဘ"),
        KeyModel("ည", "ည"), KeyModel("ာ", "ာ"), KeyModel("၊", "၊"), KeyModel("။", "။"), KeyModel("/", "/")
    )


    // --- ၂။ မြန်မာစာလုံး (Shift နှိပ်ထားချိန် Shift View) ---
    val lettersRow1Shift = listOf(
        KeyModel("ဍ", "ဍ"), KeyModel("ဋ", "ဋ"), KeyModel("ဏ", "ဏ"), KeyModel("ဃ", "ဃ"), KeyModel("ဠ", "ဠ"),
        KeyModel("ဉ", "ဉ"), KeyModel("ရ", "ရ"), KeyModel("ဂ", "ဂ"), KeyModel("ဓ", "ဓ"), KeyModel("သ", "သ")
    )

    val lettersRow2Shift = listOf(
        KeyModel("ဇ", "ဇ"), KeyModel("ဌ", "ဌ"), KeyModel("ဃ", "ဃ"), KeyModel("ဠ", "ဠ"), KeyModel("ဏ", "ဏ"),
        KeyModel("ဗ", "ဗ"), KeyModel("ဂ", "ဂ"), KeyModel("ဉ", "ဉ"), KeyModel("ဈ", "ဈ"), KeyModel("ဓ", "ဓ"),
        KeyModel("ဣ", "ဣ")
    )

    val lettersRow3Shift = listOf(
        KeyModel("ဲ", "ဲ"), KeyModel("ြ", "ြ"), KeyModel("ွ", "ွ"), KeyModel("ှ", "ှ"), KeyModel("ံ", "ံ"),
        KeyModel("့", "့"), KeyModel("ု", "ု"), KeyModel("ူ", "ူ"), KeyModel("ေ", "ေ"), KeyModel("ေါ်", "ေါ်"),
        KeyModel("်", "်"), KeyModel("ဤ", "ဤ")
    )

    val lettersRow4Shift = listOf(
        KeyModel("္", "္"), KeyModel("၌", "၌"), KeyModel("၍", "၍"), KeyModel("၎", "၎"), KeyModel("၏", "၏"),
        KeyModel("ဥ", "ဥ"), KeyModel("ဦ", "ဦ"), KeyModel("ဧ", "ဧ"), KeyModel("ဪ", "ဪ"), KeyModel("ဩ", "ဩ")
    )


    // --- ၃။ ထိုင်းကီးဘုတ် (Thai Layout) ---
    val thaiNumbersRow1 = listOf(
        KeyModel("๑", "๑"), KeyModel("๒", "๒"), KeyModel("๓", "๓"), KeyModel("๔", "๔"), KeyModel("๕", "๕"),
        KeyModel("๖", "๖"), KeyModel("๗", "๗"), KeyModel("๘", "๘"), KeyModel("๙", "๙"), KeyModel("๐", "๐")
    )

    val thaiRow1 = listOf(
        KeyModel("ๆ", "ๆ"), KeyModel("ไ", "ไ"), KeyModel("ำ", "ำ"), KeyModel("พ", "พ"), KeyModel("ะ", "ะ"),
        KeyModel("ร", "ร"), KeyModel("น", "น"), KeyModel("ย", "ย"), KeyModel("บ", "บ"), KeyModel("ล", "ล")
    )

    val thaiRow2 = listOf(
        KeyModel("ฟ", "ฟ"), KeyModel("ห", "ห"), KeyModel("ก", "ก"), KeyModel("ด", "ด"), KeyModel("เ", "เ"),
        KeyModel("้", "้"), KeyModel("่", "่"), KeyModel("า", "า"), KeyModel("ส", "ส"), KeyModel("ว", "ว")
    )

    val thaiRow3 = listOf(
        KeyModel("ผ", "ผ"), KeyModel("ป", "ป"), KeyModel("แ", "แ"), KeyModel("อ", "อ"), KeyModel("ิ", "ิ"),
        KeyModel("ี", "ี"), KeyModel("ต", "ต"), KeyModel("จ", "จ"), KeyModel("ข", "ข"), KeyModel("ช", "ช")
    )

    val thaiRow1Shift = listOf(
        KeyModel("๑", "๑"), KeyModel("๒", "๒"), KeyModel("๓", "๓"), KeyModel("๔", "๔"), KeyModel("๕", "๕"),
        KeyModel("๖", "๖"), KeyModel("๗", "๗"), KeyModel("๘", "๘"), KeyModel("๙", "๙"), KeyModel("๐", "๐")
    )

    val thaiRow2Shift = listOf(
        KeyModel("ฎ", "ฎ"), KeyModel("ฑ", "ฑ"), KeyModel("ธ", "ธ"), KeyModel("ณ", "ณ"), KeyModel("ญ", "ญ"),
        KeyModel("ฐ", "ฐ"), KeyModel("ฅ", "ฅ"), KeyModel("ฆ", "ฆ"), KeyModel("ฏ", "ฏ"), KeyModel("โ", "โ")
    )

    val thaiRow3Shift = listOf(
        KeyModel("ษ", "ษ"), KeyModel("ศ", "ศ"), KeyModel("ซ", "ซ"), KeyModel("ฉ", "ฉ"), KeyModel("ฮ", "ฮ"),
        KeyModel("๋", "๋"), KeyModel("๊", "๊"), KeyModel("ฤ", "ฤ"), KeyModel("ภ", "ภ"), KeyModel("ฬ", "ฬ")
    )

    val thaiRow4Shift = listOf(
        KeyModel("ฒ", "ฒ"), KeyModel("ฉ", "ฉ"), KeyModel("ฮ", "ฮ"), KeyModel("ธ", "ธ"), KeyModel("พิ", "พิ"),
        KeyModel("ึ", "ึ"), KeyModel("ื", "ื"), KeyModel("ภ", "ภ"), KeyModel("ถ", "ถ"), KeyModel("ผ", "ผ")
    )


    // --- ၄။ အင်္ဂလိပ်ကီးဘုတ် (English Layout) ---
    val englishNumbersRow1 = listOf(
        KeyModel("1", "1"), KeyModel("2", "2"), KeyModel("3", "3"), KeyModel("4", "4"), KeyModel("5", "5"),
        KeyModel("6", "6"), KeyModel("7", "7"), KeyModel("8", "8"), KeyModel("9", "9"), KeyModel("0", "0")
    )

    val englishRow1 = listOf(
        KeyModel("q", "q"), KeyModel("w", "w"), KeyModel("e", "e"), KeyModel("r", "r"), KeyModel("t", "t"),
        KeyModel("y", "y"), KeyModel("u", "u"), KeyModel("i", "i"), KeyModel("o", "o"), KeyModel("p", "p")
    )

    val englishRow2 = listOf(
        KeyModel("a", "a"), KeyModel("s", "s"), KeyModel("d", "d"), KeyModel("f", "f"), KeyModel("g", "g"),
        KeyModel("h", "h"), KeyModel("j", "j"), KeyModel("k", "k"), KeyModel("l", "l")
    )

    val englishRow3 = listOf(
        KeyModel("z", "z"), KeyModel("x", "x"), KeyModel("c", "c"), KeyModel("v", "v"), KeyModel("b", "b"),
        KeyModel("n", "n"), KeyModel("m", "m")
    )


    // --- ၅။ ဂဏန်းများနှင့် သင်္ကေတများ (Numbers & Symbols View) ---
    val numbersRow1 = listOf(
        KeyModel("1", "1"), KeyModel("2", "2"), KeyModel("3", "3"), KeyModel("4", "4"), KeyModel("5", "5"),
        KeyModel("6", "6"), KeyModel("7", "7"), KeyModel("8", "8"), KeyModel("9", "9"), KeyModel("0", "0")
    )

    val numbersRow2 = listOf(
        KeyModel("-", "-"), KeyModel("/", "/"), KeyModel(":", ":"), KeyModel(";", ";"), KeyModel("(", "("),
        KeyModel(")", ")"), KeyModel("$", "$"), KeyModel("&", "&"), KeyModel("@", "@"), KeyModel("\"", "\"")
    )

    val numbersRow3 = listOf(
        KeyModel(".", "."), KeyModel(",", ","), KeyModel("?", "?"), KeyModel("!", "!"), KeyModel("'", "'")
    )

    val symbolsRow1 = listOf(
        KeyModel("[", "["), KeyModel("]", "]"), KeyModel("{", "{"), KeyModel("}", "}"), KeyModel("#", "#"),
        KeyModel("%", "%"), KeyModel("^", "^"), KeyModel("*", "*"), KeyModel("+", "+"), KeyModel("=", "=")
    )

    val symbolsRow2 = listOf(
        KeyModel("_", "_"), KeyModel("\\", "\\"), KeyModel("|", "|"), KeyModel("~", "~"), KeyModel("<", "<"),
        KeyModel(">", ">"), KeyModel("€", "€"), KeyModel("£", "£"), KeyModel("¥", "¥"), KeyModel("•", "•")
    )

    val symbolsRow3 = listOf(
        KeyModel(".", "."), KeyModel(",", ","), KeyModel("?", "?"), KeyModel("!", "!"), KeyModel("'", "'")
    )


    // --- ၆။ အီမိုဂျီ (Emoji View) ---
    val emojiRow1 = listOf(
        KeyModel("😀", "😀"), KeyModel("😂", "😂"), KeyModel("😍", "😍"), KeyModel("👍", "👍"), KeyModel("🙏", "🙏"),
        KeyModel("🔥", "🔥"), KeyModel("❤️", "❤️"), KeyModel("🎉", "🎉"), KeyModel("✨", "✨"), KeyModel("😊", "😊")
    )

    val emojiRow2 = listOf(
        KeyModel("🤔", "🤔"), KeyModel("😎", "😎"), KeyModel("😭", "😭"), KeyModel("😮", "😮"), KeyModel("😡", "😡"),
        KeyModel("👏", "👏"), KeyModel("💔", "💔"), KeyModel("💪", "💪"), KeyModel("💯", "💯"), KeyModel("🌟", "🌟")
    )

    val emojiRow3 = listOf(
        KeyModel("😴", "😴"), KeyModel("😅", "😅"), KeyModel("🥺", "🥺"), KeyModel("🤣", "🤣"), KeyModel("🤩", "🤩"),
        KeyModel("🙌", "🙌"), KeyModel("🌹", "🌹"), KeyModel("🎈", "🎈"), KeyModel("☕", "☕"), KeyModel("🎯", "🎯")
    )

    val emojiRow4 = listOf(
        KeyModel("🇲🇲", "🇲🇲"), KeyModel("🇹🇭", "🇹🇭"), KeyModel("🇺🇸", "🇺🇸"), KeyModel("🎵", "🎵"), KeyModel("🎮", "🎮"),
        KeyModel("🍕", "🍕"), KeyModel("💵", "💵"), KeyModel("🚗", "🚗"), KeyModel("✈️", "✈️"), KeyModel("🏠", "🏠")
    )
}

    val lettersRow3Shift = listOf(
        KeyModel("ဗ"), KeyModel("ှ"), KeyModel("ီ"), KeyModel("္"), KeyModel("ွ"),
        KeyModel("ံ"), KeyModel("ဲ"), KeyModel("ဒ"), KeyModel("ဓ"), KeyModel("ဂ"),
        KeyModel("\""), KeyModel("ၑ")
    )
    val lettersRow4Shift = listOf(
        KeyModel("ဇ"), KeyModel("ဌ"), KeyModel("ဃ"), KeyModel("ဠ"), KeyModel("ယ"),
        KeyModel("ဉ"), KeyModel("ဦ"), KeyModel("?"), KeyModel("!"), KeyModel("\\")
    )

    // ---------- Thai (Kedmanee standard) ----------
    val thaiNumbersRow1 = listOf(
        KeyModel("๑"), KeyModel("๒"), KeyModel("๓"), KeyModel("๔"), KeyModel("ู"),
        KeyModel("ึ"), KeyModel("ค"), KeyModel("ต"), KeyModel("จ"), KeyModel("ข"),
        KeyModel("ช")
    )
    val thaiRow1 = listOf(
        KeyModel("ๆ"), KeyModel("ไ"), KeyModel("ำ"), KeyModel("พ"), KeyModel("ะ"),
        KeyModel("ั"), KeyModel("ี"), KeyModel("ร"), KeyModel("น"), KeyModel("ย"),
        KeyModel("บ"), KeyModel("ล")
    )
    val thaiRow2 = listOf(
        KeyModel("ฟ"), KeyModel("ห"), KeyModel("ก"), KeyModel("ด"), KeyModel("เ"),
        KeyModel("้"), KeyModel("่"), KeyModel("า"), KeyModel("ส"), KeyModel("ว"),
        KeyModel("ง")
    )
    val thaiRow3 = listOf(
        KeyModel("ผ"), KeyModel("ป"), KeyModel("แ"), KeyModel("อ"), KeyModel("ิ"),
        KeyModel("ื"), KeyModel("ท"), KeyModel("ม"), KeyModel("ใ"), KeyModel("ฝ")
    )

    // ---------- Thai: shifted ----------
    val thaiRow1Shift = listOf(
        KeyModel("๕"), KeyModel("๖"), KeyModel("๗"), KeyModel("๘"), KeyModel("๙"),
        KeyModel("๐"), KeyModel("ฆ"), KeyModel("ศ"), KeyModel("ซ"), KeyModel("ญ"),
        KeyModel("ธ")
    )
    val thaiRow2Shift = listOf(
        KeyModel("+"), KeyModel("๑"), KeyModel("/"), KeyModel("ภ"), KeyModel("ถ"),
        KeyModel("ุ"), KeyModel("ึ"), KeyModel("ค"), KeyModel("ต"), KeyModel("จ"),
        KeyModel("ข"), KeyModel("ช")
    )
    val thaiRow3Shift = listOf(
        KeyModel("ฤ"), KeyModel("ฆ"), KeyModel("ฏ"), KeyModel("โ"), KeyModel("ฌ"),
        KeyModel("็"), KeyModel("์"), KeyModel("ํ"), KeyModel("ษ"), KeyModel("ศ"),
        KeyModel("ซ")
    )
    val thaiRow4Shift = listOf(
        KeyModel("("), KeyModel(")"), KeyModel("ฉ"), KeyModel("ฮ"), KeyModel("ฺ"),
        KeyModel("์"), KeyModel("?"), KeyModel("ฒ"), KeyModel("ฬ"), KeyModel("ฦ")
    )

    // ---------- Numbers layer ----------
    val numbersRow1 = listOf(
        KeyModel("၁"), KeyModel("၂"), KeyModel("၃"), KeyModel("၄"), KeyModel("၅"),
        KeyModel("၆"), KeyModel("၇"), KeyModel("၈"), KeyModel("၉"), KeyModel("၀")
    )
    val numbersRow2 = listOf(
        KeyModel("@"), KeyModel("#"), KeyModel("%"), KeyModel("&"), KeyModel("-"),
        KeyModel("+"), KeyModel("("), KeyModel(")"), KeyModel("/")
    )
    val numbersRow3 = listOf(
        KeyModel("*"), KeyModel("\""), KeyModel("'"), KeyModel(":"), KeyModel(";"),
        KeyModel("!"), KeyModel("?"), KeyModel("၊"), KeyModel("။")
    )

    // ---------- Symbols layer ----------
    val symbolsRow1 = listOf(
        KeyModel("["), KeyModel("]"), KeyModel("{"), KeyModel("}"), KeyModel("#"),
        KeyModel("%"), KeyModel("^"), KeyModel("*"), KeyModel("+"), KeyModel("=")
    )
    val symbolsRow2 = listOf(
        KeyModel("_"), KeyModel("\\"), KeyModel("|"), KeyModel("~"), KeyModel("<"),
        KeyModel(">"), KeyModel("$"), KeyModel("€"), KeyModel("¥")
    )
    val symbolsRow3 = listOf(
        KeyModel("."), KeyModel(","), KeyModel("?"), KeyModel("!"), KeyModel("'"),
        KeyModel("\""), KeyModel(":"), KeyModel(";"), KeyModel("/")
    )

    // ---------- English (basic QWERTY) ----------
    val englishRow1 = listOf(
        KeyModel("q"), KeyModel("w"), KeyModel("e"), KeyModel("r"), KeyModel("t"),
        KeyModel("y"), KeyModel("u"), KeyModel("i"), KeyModel("o"), KeyModel("p")
    )
    val englishRow2 = listOf(
        KeyModel("a"), KeyModel("s"), KeyModel("d"), KeyModel("f"), KeyModel("g"),
        KeyModel("h"), KeyModel("j"), KeyModel("k"), KeyModel("l")
    )
    val englishRow3 = listOf(
        KeyModel("z"), KeyModel("x"), KeyModel("c"), KeyModel("v"),
        KeyModel("b"), KeyModel("n"), KeyModel("m")
    )
    val englishNumbersRow1 = listOf(
        KeyModel("1"), KeyModel("2"), KeyModel("3"), KeyModel("4"), KeyModel("5"),
        KeyModel("6"), KeyModel("7"), KeyModel("8"), KeyModel("9"), KeyModel("0")
    )

    // ---------- Emoji ----------
    val emojiRow1 = listOf(
        "😀", "😁", "😂", "🤣", "😊", "😍", "😘", "😜", "🤔", "😎"
    ).map { KeyModel(it) }
    val emojiRow2 = listOf(
        "👍", "👎", "👏", "🙏", "💪", "❤️", "🔥", "🎉", "✅", "❌"
    ).map { KeyModel(it) }
    val emojiRow3 = listOf(
        "😢", "😭", "😡", "😴", "🥰", "😅", "🙄", "😇", "🤗", "👋"
    ).map { KeyModel(it) }
    val emojiRow4 = listOf(
        "🇹🇭", "🇲🇲", "🇺🇸", "💯", "⭐", "💬", "🌍", "🎶", "📸", "✨"
    ).map { KeyModel(it) }
}
