package com.myanmar.keyboard

object MyanmarLayout {

    // ---------- Letters: normal (unshifted) ----------
    val lettersRow1 = listOf(
        KeyModel("ၐ"), KeyModel("၁"), KeyModel("၂"), KeyModel("၃"), KeyModel("၄"),
        KeyModel("၅"), KeyModel("၆"), KeyModel("၇"), KeyModel("၈"), KeyModel("၉"),
        KeyModel("၀"), KeyModel("-"), KeyModel("=")
    )
    val lettersRow2 = listOf(
        KeyModel("ဆ"), KeyModel("တ"), KeyModel("န"), KeyModel("မ"), KeyModel("အ"),
        KeyModel("ပ"), KeyModel("က"), KeyModel("င"), KeyModel("သ"), KeyModel("စ"),
        KeyModel("ဟ"), KeyModel("ဩ")
    )
    val lettersRow3 = listOf(
        KeyModel("ေ"), KeyModel("ျ"), KeyModel("ိ"), KeyModel("်"), KeyModel("ါ"),
        KeyModel("့"), KeyModel("ြ"), KeyModel("ု"), KeyModel("ူ"), KeyModel("း"),
        KeyModel("'"), KeyModel("၏")
    )
    val lettersRow4 = listOf(
        KeyModel("ဖ"), KeyModel("ထ"), KeyModel("ခ"), KeyModel("လ"), KeyModel("ဘ"),
        KeyModel("ည"), KeyModel("ာ"), KeyModel("၊"), KeyModel("။"), KeyModel("/")
    )

    // ---------- Letters: shifted ----------
    val lettersRow1Shift = listOf(
        KeyModel("ဎ"), KeyModel("ဍ"), KeyModel("ၒ"), KeyModel("ဋ"), KeyModel("ၓ"),
        KeyModel("ၔ"), KeyModel("ၕ"), KeyModel("ရ"), KeyModel("*"), KeyModel("("),
        KeyModel(")"), KeyModel("_"), KeyModel("+")
    )
    val lettersRow2Shift = listOf(
        KeyModel("ဈ"), KeyModel("ဝ"), KeyModel("ဣ"), KeyModel("၎"), KeyModel("ဤ"),
        KeyModel("၌"), KeyModel("ဥ"), KeyModel("၍"), KeyModel("ဿ"), KeyModel("ဏ"),
        KeyModel("ဧ"), KeyModel("ဪ")
    )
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
