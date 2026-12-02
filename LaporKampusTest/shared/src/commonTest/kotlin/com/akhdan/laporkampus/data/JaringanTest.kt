package com.akhdan.laporkampus.data

import com.akhdan.laporkampus.ai.AsistenGemini
import com.akhdan.laporkampus.ai.SaranLaporan
import com.akhdan.laporkampus.ai.kuotaHabis
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** Server palsu lewat MockEngine: tanpa internet dan tanpa kunci API. */
class JaringanTest {
    private val json = headersOf(HttpHeaders.ContentType, "application/json")

    private fun klien(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        HttpClient(MockEngine(handler)) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            expectSuccess = true
        }

    private val daftarJson = """[
        {"userId":1,"id":1,"title":"delectus aut autem","completed":false,"kunciBaru":"diabaikan"},
        {"userId":2,"id":3,"title":"fugiat veniam","completed":false},
        {"userId":2,"id":4,"title":"et porro","completed":true}]"""

    @Test
    fun semuaDiterjemahkanDariDtoKeLaporan() = runTest {
        val sumber = SumberLaporanJaringan(LaporanApi(klien { respond(daftarJson, HttpStatusCode.OK, json) }))
        val hasil = sumber.semua()
        assertEquals(3, hasil.size)
        assertEquals("Delectus aut autem", hasil[0].judul)       // huruf pertama dikapitalkan
        assertEquals("Gedung A", hasil[0].lokasi)                // userId 1
        assertEquals(StatusLaporan.Baru, hasil[0].status)
        assertIs<StatusLaporan.Diproses>(hasil[1].status)        // id % 3 == 0
        assertIs<StatusLaporan.Selesai>(hasil[2].status)         // completed = true
    }

    @Test
    fun idTidakAdaMenjadiClientRequestExceptionDanPesanRamah() = runTest {
        val sumber = SumberLaporanJaringan(LaporanApi(klien { respond("{}", HttpStatusCode.NotFound, json) }))
        val e = assertFailsWith<ClientRequestException> { sumber.ambil(99999) }
        assertEquals("Laporan tidak ditemukan.", pesanUntuk(e))
    }

    @Test
    fun serverErrorMenjadiPesanServerBermasalah() = runTest {
        val sumber = SumberLaporanJaringan(LaporanApi(klien { respond("oops", HttpStatusCode.InternalServerError) }))
        val e = assertFailsWith<Exception> { sumber.semua() }
        assertEquals("Server sedang bermasalah. Coba lagi nanti.", pesanUntuk(e))
    }

    @Test
    fun kirimMemberiIdUnikDanLaporanMunculDiDaftar() = runTest {
        var bodyDikirim = ""
        val api = LaporanApi(klien { req ->
            if (req.method.value == "POST") {
                bodyDikirim = req.body.toByteArray().decodeToString()
                respond("""{"id":201,"title":"AC mati"}""", HttpStatusCode.Created, json)
            } else respond(daftarJson, HttpStatusCode.OK, json)
        })
        val sumber = SumberLaporanJaringan(api)
        val a = sumber.kirim(Laporan(0, "AC mati", "GKU 1", "AC", "Tinggi", foto = byteArrayOf(1, 2)))
        val b = sumber.kirim(Laporan(0, "Kursi patah", "GKU 2"))
        assertEquals(1000, a.id)
        assertEquals(1001, b.id)
        assertTrue("\"title\":\"Kursi patah\"" in bodyDikirim, bodyDikirim)   // body POST terakhir berisi judul laporan
        assertTrue("\"lokasi\":\"GKU 2\"" in bodyDikirim, bodyDikirim)
        val daftar = sumber.semua()
        assertEquals(1001, daftar.first().id)               // yang terbaru di atas
        assertEquals("Tinggi", sumber.ambil(1000).urgensi)  // laporan lokal ditemukan tanpa ke server
        assertEquals(2, sumber.ambil(1000).foto?.size)
    }

    // ---------- AsistenGemini ----------
    private val jawabanGemini = """{"candidates":[{"content":{"parts":[{"text":"{\"kategori\":\"AC\",\"gedung\":\"GKU 1\",\"urgensi\":\"Tinggi\",\"alasan\":\"licin\"}","thoughtSignature":"abc"}],"role":"model"},"finishReason":"STOP"}],"modelVersion":"x"}"""

    @Test
    fun geminiBerhasilMembacaJawabanDuaLapis() = runTest {
        var url = ""
        var body = ""
        val asisten = AsistenGemini(klien { req ->
            url = req.url.toString(); body = req.body.toByteArray().decodeToString()
            respond(jawabanGemini, HttpStatusCode.OK, json)
        }, "kunci-uji")
        val hasil = asisten.sarankan("AC netes").getOrThrow()
        assertEquals(SaranLaporan("AC", "GKU 1", "Tinggi", "licin"), hasil)
        assertTrue("key=kunci-uji" in url)
        assertTrue("responseSchema" in body && "Deskripsi pelapor: AC netes" in body)
    }

    @Test
    fun geminiKuotaHabisMenjadiFailureDenganTandaKuota() = runTest {
        val asisten = AsistenGemini(klien { respond("{}", HttpStatusCode.TooManyRequests, json) }, "k")
        val e = asisten.sarankan("x").exceptionOrNull()!!
        assertTrue(e.kuotaHabis())
    }

    @Test
    fun geminiJawabanKosongAtauRusakMenjadiFailure() = runTest {
        val kosong = AsistenGemini(klien { respond("""{"candidates":[]}""", HttpStatusCode.OK, json) }, "k")
        assertTrue(kosong.sarankan("x").isFailure)
        val rusak = AsistenGemini(klien {
            respond("""{"candidates":[{"content":{"parts":[{"text":"Berikut hasilnya: bukan json"}]}}]}""", HttpStatusCode.OK, json)
        }, "k")
        assertTrue(rusak.sarankan("x").isFailure)    // tidak boleh mengisi form dengan tebakan
    }

    // ---------- SumberLaporanPalsu ----------
    @Test
    fun sumberPalsuMenyimpanLaporanBaru() = runTest {
        val sumber = SumberLaporanPalsu()
        val baru = sumber.kirim(Laporan(0, "Pintu macet", "GKU 2"))
        assertEquals(4, baru.id)
        assertEquals("Pintu macet", sumber.ambil(4).judul)
        assertEquals(4, sumber.semua().size)
    }
}
