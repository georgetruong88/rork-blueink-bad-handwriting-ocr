package com.rork.inkscribeocr.models

enum class Language(
    val id: String,
    val displayName: String,
    val nativeName: String,
    val flag: String,
    val promptHint: String,
) {
    ENGLISH("en", "English", "English", "\uD83C\uDDEC\uD83C\uDDE7", "English"),
    VIETNAMESE("vi", "Vietnamese", "Tiếng Việt", "\uD83C\uDDFB\uD83C\uDDF3", "Vietnamese (preserve diacritics)"),
    CHINESE_SIMPLIFIED("zh-CN", "Chinese (Simplified)", "简体中文", "\uD83C\uDDE8\uD83C\uDDF3", "Simplified Chinese (简体)"),
    CHINESE_TRADITIONAL("zh-TW", "Chinese (Traditional)", "繁體中文", "\uD83C\uDDF9\uD83C\uDDFC", "Traditional Chinese (繁體)"),
    KOREAN("ko", "Korean", "한국어", "\uD83C\uDDF0\uD83C\uDDF7", "Korean (Hangul)"),
    JAPANESE("ja", "Japanese", "日本語", "\uD83C\uDDEF\uD83C\uDDF5", "Japanese (mixed hiragana, katakana, kanji)"),
    SPANISH("es", "Spanish", "Español", "\uD83C\uDDEA\uD83C\uDDF8", "Spanish (preserve accents)"),
    FRENCH("fr", "French", "Français", "\uD83C\uDDEB\uD83C\uDDF7", "French (preserve accents and ligatures)");

    companion object {
        fun fromId(id: String): Language = entries.firstOrNull { it.id == id } ?: ENGLISH
        val all: List<Language> = entries.toList()
    }
}
