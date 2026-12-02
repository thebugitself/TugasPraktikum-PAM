package com.akhdan.laporkampus.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
// Sesuai ai.google.dev/gemini-api/docs/models (Stable). Pengganti resmi gemini-2.5-flash.
const val GEMINI_MODEL = "gemini-3.5-flash-lite"
const val URL_GEMINI = "$GEMINI_BASE_URL/$GEMINI_MODEL:generateContent"

class AsistenGemini(
    private val client: HttpClient,
    private val kunci: String,
) : AsistenLaporan {
    private val json = Json { ignoreUnknownKeys = true }

    // try/catch, bukan runCatching: pembatalan coroutine (CancellationException) harus dilempar ulang.
    override suspend fun sarankan(isi: String): Result<SaranLaporan> = try {
        val jawab: GeminiResponse = client.post(URL_GEMINI) {
            parameter("key", kunci)
            contentType(ContentType.Application.Json)
            setBody(permintaan(susunPrompt(isi)))
        }.body()
        val teks = jawab.candidates?.firstOrNull()
            ?.content?.parts?.firstOrNull()?.text
            ?: error("Gemini tidak memberi jawaban")
        Result.success(json.decodeFromString<SaranLaporan>(teks))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}

/** Kuota habis (429): pesan khusus, jangan diulang otomatis. */
fun Throwable.kuotaHabis() = this is ClientRequestException && response.status.value == 429

/** Pesan error Ktor memuat URL lengkap termasuk ?key=... Sensor sebelum masuk log. */
fun sensorKunci(teks: String?): String =
    teks.orEmpty().replace(Regex("key=[^&\\s)\"]+"), "key=***")
