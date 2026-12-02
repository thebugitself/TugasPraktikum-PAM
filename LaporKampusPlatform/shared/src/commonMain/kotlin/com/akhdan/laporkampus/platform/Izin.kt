package com.akhdan.laporkampus.platform

import androidx.compose.runtime.Composable

/** Membuka halaman pengaturan aplikasi (tempat pengguna mengaktifkan izin yang ditolak). */
@Composable
expect fun rememberBukaPengaturan(): () -> Unit

/** Meminta izin notifikasi (Android 13 ke atas). Hasil true bila boleh menampilkan notifikasi. */
@Composable
expect fun rememberIzinNotifikasi(hasil: (Boolean) -> Unit): () -> Unit

/** Status izin kamera saat ini, untuk Hands-on 2. Desktop selalu true. */
@Composable
expect fun izinKameraDiberikan(refresh: Int): Boolean
