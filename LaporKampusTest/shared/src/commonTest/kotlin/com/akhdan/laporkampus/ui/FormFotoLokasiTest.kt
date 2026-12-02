package com.akhdan.laporkampus.ui

import com.akhdan.laporkampus.data.SumberUji
import com.akhdan.laporkampus.platform.HasilFoto
import com.akhdan.laporkampus.platform.HasilLokasi
import com.akhdan.laporkampus.platform.Koordinat
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Aturan foto dan lokasi: tidak butuh kamera atau GPS karena hasilnya hanya sealed class biasa. */
class FormFotoLokasiTest {
    private fun vm() = FormLaporanViewModel(SumberUji())

    @Test
    fun fotoBerhasilDilampirkan() {
        val vm = vm()
        vm.lampirkanFoto(HasilFoto.Berhasil(byteArrayOf(1, 2, 3)))
        assertContentEquals(byteArrayOf(1, 2, 3), vm.uiState.value.foto)
        assertFalse(vm.uiState.value.izinKameraDitolak)
    }

    @Test
    fun izinKameraDitolakTetapBolehKirimTanpaFoto() {
        val vm = vm()
        vm.lampirkanFoto(HasilFoto.IzinDitolak)
        assertTrue(vm.uiState.value.izinKameraDitolak)
        assertNull(vm.uiState.value.foto)
        assertNotNull(vm.uiState.value.infoFoto)
        vm.ubahJudul("AC mati"); vm.ubahLokasi("GKU 1")
        assertTrue(vm.uiState.value.bisaKirim)      // satu izin ditolak tidak mengunci form
    }

    @Test
    fun fotoDibatalkanTidakMengubahFotoLama() {
        val vm = vm()
        vm.lampirkanFoto(HasilFoto.Berhasil(byteArrayOf(9)))
        vm.lampirkanFoto(HasilFoto.Dibatalkan)
        assertEquals(1, vm.uiState.value.foto?.size)
    }

    @Test
    fun hapusFotoMengosongkanFoto() {
        val vm = vm()
        vm.lampirkanFoto(HasilFoto.Berhasil(byteArrayOf(9)))
        vm.hapusFoto()
        assertNull(vm.uiState.value.foto)
    }

    @Test
    fun lokasiDiisiGedungTerdekat() {
        val vm = vm()
        // Tepat di koordinat GKU 2 (lihat GEDUNG_KAMPUS) -> gedung terdekat GKU 2.
        vm.terapkanLokasi(HasilLokasi.Dapat(Koordinat(-5.3592, 105.3141)))
        assertEquals("GKU 2", vm.uiState.value.lokasi)
        assertEquals("Gedung terdekat: GKU 2", vm.uiState.value.infoLokasi)
    }

    @Test
    fun lokasiDitolakMenyuruhPilihDariDaftar() {
        val vm = vm()
        vm.terapkanLokasi(HasilLokasi.IzinDitolak)
        assertTrue(vm.uiState.value.izinLokasiDitolak)
        assertEquals("", vm.uiState.value.lokasi)
        vm.pilihGedung("Labtek 1")
        assertEquals("Labtek 1", vm.uiState.value.lokasi)
    }

    @Test
    fun lokasiTidakTersediaTidakMengisiApaPun() {
        val vm = vm()
        vm.terapkanLokasi(HasilLokasi.TidakTersedia)
        assertEquals("", vm.uiState.value.lokasi)
        assertNotNull(vm.uiState.value.infoLokasi)
    }
}
