package com.akhdan.laporkampus.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Satu HttpClient untuk seluruh aplikasi. Jangan dibuat per pemanggilan. */
fun buatClient(timeoutMs: Long = 10_000) = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = timeoutMs
    }
    expectSuccess = true
}
