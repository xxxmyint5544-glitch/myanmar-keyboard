package com.myanmar.keyboard

object MyanmarLayout {

    val lettersRow1 = listOf(
        KeyModel("၁", "၁"), KeyModel("၂", "၂"), KeyModel("၃", "၃"), KeyModel("၄", "၄"), KeyModel("၅", "၅"),
        KeyModel("၆", "၆"), KeyModel("၇", "၇"), KeyModel("၈", "၈"), KeyModel("၉", "၉"), KeyModel("၀", "၀")
    )

    val lettersRow2 = listOf(
        KeyModel("ဆ", "ဆ"), KeyModel("တ", "တ"), KeyModel("န", "န"), KeyModel("မ", "မ"), KeyModel("အ", "အ"),
        KeyModel("ပ", "ပ"), KeyModel("က", "က"), KeyModel("င", "င"), KeyModel("သ", "သ"), KeyModel("စ", "စ"),
        KeyModel("ဟ", "ဟ"), KeyModel("ယ", "ယ")
    )

    val lettersRow3 = listOf(
        KeyModel("ေ", "ေ"), KeyModel("ဖ", "ဖ"), KeyModel("ရ", "ရ"), KeyModel("ြ", "ြ"), KeyModel("ျ", "ျ"),
        KeyModel("ု", "ု"), KeyModel("ိ", "ိ"), KeyModel("ီ", "ီ"), KeyModel("း", "း"), KeyModel("ဲ", "ဲ"),
        KeyModel("်", "်"), KeyModel("၏", "၏")
    )

    val lettersRow4 = listOf(
        KeyModel("ဖ", "ဖ"), KeyModel("ထ", "ထ"), KeyModel("ခ", "ခ"), KeyModel("လ", "လ"), KeyModel("ဘ", "ဘ"),
        KeyModel("ည", "ည"), KeyModel("ာ", "ာ"), KeyModel("ါ", "ါ"), KeyModel("၊", "၊"), KeyModel("။", "။")
    )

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
        KeyModel("ဥ", "ဥ"), KeyModel("ဦ", "ဦ"), KeyModel("ဧ", "ဧ"), KeyModel("ဪ", "ဪ"), KeyModel("၌", "၌")
    )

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

    val englishRow1Shift = listOf(
        KeyModel("Q", "Q"), KeyModel("W", "W"), KeyModel("E", "E"), KeyModel("R", "R"), KeyModel("T", "T"),
        KeyModel("Y", "Y"), KeyModel("U", "U"), KeyModel("I", "I"), KeyModel("O", "O"), KeyModel("P", "P")
    )

    val englishRow2Shift = listOf(
        KeyModel("A", "A"), KeyModel("S", "S"), KeyModel("D", "D"), KeyModel("F", "F"), KeyModel("G", "G"),
        KeyModel("H", "H"), KeyModel("J", "J"), KeyModel("K", "K"), KeyModel("L", "L")
    )

    val englishRow3Shift = listOf(
        KeyModel("Z", "Z"), KeyModel("X", "X"), KeyModel("C", "C"), KeyModel("V", "V"), KeyModel("B", "B"),
        KeyModel("N", "N"), KeyModel("M", "M")
    )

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
