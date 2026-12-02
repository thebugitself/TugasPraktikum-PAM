package com.akhdan.laporkampus.platform

import androidx.compose.runtime.Composable

// CATATAN: implementasi iOS di bawah masih kerangka (belum diuji, tidak ada Mac).
// Rencananya: UIImagePickerController + AVCaptureDevice (kamera), CLLocationManager (lokasi),
// UNUserNotificationCenter (notifikasi), UIApplicationOpenSettingsURLString (pengaturan).

@Composable
actual fun rememberAmbilFoto(hasil: (HasilFoto) -> Unit): () -> Unit = { hasil(HasilFoto.Dibatalkan) }

@Composable
actual fun rememberAmbilLokasi(hasil: (HasilLokasi) -> Unit): () -> Unit = { hasil(HasilLokasi.TidakTersedia) }

@Composable
actual fun rememberBukaPengaturan(): () -> Unit = { println("iOS: buka Pengaturan belum diimplementasikan") }

@Composable
actual fun rememberIzinNotifikasi(hasil: (Boolean) -> Unit): () -> Unit = { hasil(true) }

@Composable
actual fun izinKameraDiberikan(refresh: Int): Boolean = true

@Composable
actual fun rememberGetar(): () -> Unit = { println("iOS: getar belum diimplementasikan") }

class PemberitahuIos : Pemberitahu {
    override fun tampilkan(judul: String, isi: String) = println("[Notifikasi iOS] $judul: $isi")
}
