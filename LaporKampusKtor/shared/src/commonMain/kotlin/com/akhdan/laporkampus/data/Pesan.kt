package com.akhdan.laporkampus.data

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException

/** Menerjemahkan exception menjadi kalimat yang dimengerti pengguna. */
fun pesanUntuk(e: Throwable): String {
    println("LaporKampus pesanUntuk: ${e::class.simpleName}: ${e.message?.take(160)}")
    return when (e) {
    is HttpRequestTimeoutException ->
        "Server terlalu lama menjawab. Coba lagi."
    is ClientRequestException ->
        if (e.response.status.value == 404) "Laporan tidak ditemukan."
        else "Permintaan ditolak server."
    is ServerResponseException ->
        "Server sedang bermasalah. Coba lagi nanti."
    is NoSuchElementException ->
        "Laporan tidak ditemukan."
    else -> "Tidak bisa terhubung. Periksa internet."
}
}
