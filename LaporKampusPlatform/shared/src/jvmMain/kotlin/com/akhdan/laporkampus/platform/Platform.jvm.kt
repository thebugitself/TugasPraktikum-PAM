package com.akhdan.laporkampus.platform

import androidx.compose.runtime.Composable
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

/** Desktop tidak punya kamera bawaan, jadi pengguna memilih berkas foto. */
@Composable
actual fun rememberAmbilFoto(hasil: (HasilFoto) -> Unit): () -> Unit = {
    val dialog = FileDialog(null as Frame?, "Pilih foto bukti", FileDialog.LOAD)
    dialog.setFilenameFilter { _, nama -> nama.lowercase().let { it.endsWith(".jpg") || it.endsWith(".jpeg") || it.endsWith(".png") } }
    dialog.isVisible = true // menunggu sampai pengguna memilih atau membatalkan
    val berkas = dialog.file?.let { File(dialog.directory, it) }
    hasil(if (berkas == null) HasilFoto.Dibatalkan else HasilFoto.Berhasil(berkas.readBytes()))
}

/** Desktop tidak punya lokasi: pengguna memilih gedung dari daftar. */
@Composable
actual fun rememberAmbilLokasi(hasil: (HasilLokasi) -> Unit): () -> Unit = { hasil(HasilLokasi.TidakTersedia) }

@Composable
actual fun rememberBukaPengaturan(): () -> Unit = { println("Desktop tidak punya pengaturan izin aplikasi") }

@Composable
actual fun rememberIzinNotifikasi(hasil: (Boolean) -> Unit): () -> Unit = { hasil(true) }

@Composable
actual fun izinKameraDiberikan(refresh: Int): Boolean = true

@Composable
actual fun rememberGetar(): () -> Unit = { println("Desktop tidak mendukung getar") }

class PemberitahuDesktop : Pemberitahu {
    override fun tampilkan(judul: String, isi: String) = println("[Notifikasi] $judul: $isi")
}
