package com.rork.inkscribeocr.data

import com.rork.inkscribeocr.Config
import com.rork.inkscribeocr.models.Confidence
import com.rork.inkscribeocr.models.Language
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

@Serializable
data class OcrResult(
    val text: String,
    val detectedLanguage: String?,
    val confidence: Confidence,
)

class OcrService {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val client = HttpClient(Android) {
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) {
            requestTimeoutMillis = 60_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 60_000
        }
    }

    private val baseUrl: String = "https://toolkit.rork.com"

    private val apiKey: String
        get() = Config.EXPO_PUBLIC_RORK_TOOLKIT_SECRET_KEY

    suspend fun recognize(base64Jpeg: String, languages: List<Language>): OcrResult {
        val hints = if (languages.isEmpty()) {
            "any script (auto-detect)"
        } else {
            languages.joinToString(", ") { it.promptHint }
        }

        val systemPrompt = """
            You are an expert OCR engine specialized in reading bad, messy, or hurried handwriting
            written in BLUE INK on WHITE PAPER.
            The handwriting may be rushed, cramped, sloppy, or partially illegible.
            Expected languages: $hints.

            Rules:
            - Transcribe the handwriting VERBATIM, preserving line breaks and punctuation exactly as written.
            - Preserve diacritics, accents, and non-Latin scripts perfectly.
            - For unreadable characters, use [?] in place of the uncertain character.
            - Do NOT translate, paraphrase, correct, or explain. Output the exact text.
            - Ignore printed headers, logos, rulings, or margin marks — only transcribe handwritten blue-ink content.
            - If the image contains no handwriting, return empty text.

            Respond ONLY with JSON matching this schema (no markdown, no code fences):
            {
              "text": "<transcribed text exactly as written>",
              "detected_language": "<ISO code like en, vi, zh-CN, zh-TW, ko, ja, es, fr, or 'mixed'>",
              "confidence": "<high | medium | low>"
            }
        """.trimIndent()

        val body = buildJsonObject {
            put("model", "google/gemini-3-flash")
            put("temperature", 0.1)
            putJsonObject("response_format") { put("type", "json_object") }
            putJsonArray("messages") {
                add(buildJsonObject {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                add(buildJsonObject {
                    put("role", "user")
                    putJsonArray("content") {
                        add(buildJsonObject {
                            put("type", "text")
                            put("content", "Transcribe the handwritten text in this image.")
                            put("text", "Transcribe the handwritten text in this image.")
                        })
                        add(buildJsonObject {
                            put("type", "image_url")
                            putJsonObject("image_url") {
                                put("url", "data:image/jpeg;base64,$base64Jpeg")
                            }
                        })
                    }
                })
            }
        }

        val response = client.post("$baseUrl/v2/vercel/v1/chat/completions") {
            header(HttpHeaders.Authorization, "Bearer $apiKey")
            contentType(ContentType.Application.Json)
            setBody(body.toString())
        }

        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw OcrException("Server returned ${response.status.value}. Please try again.")
        }

        val parsed = runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull()
            ?: throw OcrException("Could not read model response.")

        val content = parsed["choices"]?.jsonArray?.firstOrNull()
            ?.jsonObject?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.content
            ?: throw OcrException("Empty response from model.")

        val resultJson = extractJson(content)
        val obj: JsonObject = runCatching { json.parseToJsonElement(resultJson).jsonObject }
            .getOrElse { throw OcrException("Could not parse model output.") }

        val text = obj["text"]?.jsonPrimitive?.content.orEmpty()
        val lang = obj["detected_language"]?.jsonPrimitive?.content
        val conf = Confidence.parse(obj["confidence"]?.jsonPrimitive?.content)

        return OcrResult(text = text, detectedLanguage = lang, confidence = conf)
    }

    private fun extractJson(raw: String): String {
        val trimmed = raw.trim()
            .removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        return if (start >= 0 && end > start) trimmed.substring(start, end + 1) else trimmed
    }
}

class OcrException(message: String) : Exception(message)

