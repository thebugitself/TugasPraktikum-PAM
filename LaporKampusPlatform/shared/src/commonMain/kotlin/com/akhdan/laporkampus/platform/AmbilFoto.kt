package com.akhdan.laporkampus.platform

import androidx.compose.runtime.Composable

sealed interface HasilFoto {
    class Berhasil(val data: ByteArray) : HasilFoto
    data object Dibatalkan : HasilFoto
    data object IzinDitolak : HasilFoto
}

/**
 * Kebutuhan ditulis di commonMain, caranya ditulis per platform.
 * Hasil berupa ByteArray karena tipe ini ada di semua platform (Bitmap hanya di Android).
 */
@Composable
expect fun rememberAmbilFoto(hasil: (HasilFoto) -> Unit): () -> Unit
