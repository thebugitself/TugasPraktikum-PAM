package com.akhdan.laporkampus.ai

import kotlinx.coroutines.delay

interface AsistenLaporan {
    suspend fun sarankan(isi: String): Result<SaranLaporan>
}

/** Gladi bersih: layar bisa dikembangkan tanpa kunci dan tanpa memakai kuota. Juga cadangan demo. */
class AsistenPalsu : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        delay(1000)
        return Result.success(SaranLaporan("AC", "GKU 1", "Sedang", "data palsu (mode demo, bukan dari Gemini)"))
    }
}
