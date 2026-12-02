package com.akhdan.laporkampus.di

import com.akhdan.laporkampus.ai.AsistenGemini
import com.akhdan.laporkampus.ai.AsistenLaporan
import com.akhdan.laporkampus.ai.AsistenPalsu
import com.akhdan.laporkampus.data.Laporan
import com.akhdan.laporkampus.data.LaporanApi
import com.akhdan.laporkampus.data.Sumber
import com.akhdan.laporkampus.data.SumberLaporanJaringan
import com.akhdan.laporkampus.data.buatClient
import com.akhdan.laporkampus.ui.AsistenViewModel
import com.akhdan.laporkampus.ui.DaftarViewModel
import com.akhdan.laporkampus.ui.DetailViewModel
import com.akhdan.laporkampus.ui.FormLaporanViewModel
import com.akhdan.laporkampus.ui.IsianAwal
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Kunci API dari titik masuk platform (BuildConfig di Android, variabel lingkungan di desktop). */
class KunciGemini(val nilai: String)

private val KLIEN_AI = named("klienAi")

val dataModule = module {
    // Satu HttpClient untuk seluruh aplikasi. AI butuh timeout lebih longgar.
    single { buatClient() }
    single(KLIEN_AI) { buatClient(15_000) }
    single { LaporanApi(get()) }
    // single: semua layar berbagi satu sumber, jadi laporan yang dikirim form terlihat oleh detail.
    single<Sumber<Laporan>> { SumberLaporanJaringan(get()) }
    // Mengganti asisten cukup di satu baris ini. Tanpa kunci: AsistenPalsu (mode demo).
    single<AsistenLaporan> {
        val kunci = get<KunciGemini>().nilai
        if (kunci.isBlank()) AsistenPalsu() else AsistenGemini(get(KLIEN_AI), kunci)
    }
}

val uiModule = module {
    viewModel { DaftarViewModel(get()) }
    viewModel { AsistenViewModel(get()) }
    viewModel { (id: Int) -> DetailViewModel(id, get()) }
    viewModel { params -> FormLaporanViewModel(get(), params.getOrNull<IsianAwal>()) }
}
