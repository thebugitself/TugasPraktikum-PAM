package com.akhdan.laporkampus.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

// Alamat API, tanpa garis miring di akhir. Server latihan gratis tanpa kunci.
// "/todos" dipakai sebagai pengganti "/laporan" (lihat README).
const val BASE_URL = "https://jsonplaceholder.typicode.com"

class LaporanApi(private val client: HttpClient, private val baseUrl: String = BASE_URL) {
    // Dibatasi 20 supaya daftar tidak 200 baris.
    suspend fun semua(): List<LaporanDto> =
        client.get("$baseUrl/todos") { url.parameters.append("_limit", "20") }.body()

    suspend fun ambil(id: Int): LaporanDto =
        client.get("$baseUrl/todos/$id").body()

    suspend fun kirim(baru: LaporanBaruDto): LaporanDto =
        client.post("$baseUrl/todos") {
            contentType(ContentType.Application.Json)
            setBody(baru)
        }.body()
}
