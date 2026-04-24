package com.rork.inkscribeocr.models

import android.net.Uri

data class Scan(
    val id: String,
    val imageUri: Uri,
    val languages: List<Language>,
    val text: String,
    val detectedLanguage: String?,
    val confidence: Confidence,
    val createdAt: Long,
) {
    val preview: String
        get() = text.trim().lines().firstOrNull { it.isNotBlank() }?.take(80) ?: ""
}

enum class Confidence(val label: String) {
    HIGH("Clear"),
    MEDIUM("Readable"),
    LOW("Messy");

    companion object {
        fun parse(raw: String?): Confidence = when (raw?.lowercase()?.trim()) {
            "high", "clear" -> HIGH
            "low", "messy", "bad" -> LOW
            else -> MEDIUM
        }
    }
}
