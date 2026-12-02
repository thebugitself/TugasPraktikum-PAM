package com.akhdan.laporkampus

import com.akhdan.laporkampus.domain.gedungTerdekat
import com.akhdan.laporkampus.platform.Koordinat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GedungTerdekatTest {
    private val gedung = mapOf(
        "GKU 1" to Koordinat(1.0, 1.0),
        "GKU 2" to Koordinat(1.0, 3.0),
        "Labtek 1" to Koordinat(4.0, 1.0),
    )

    @Test
    fun contohModul() = assertEquals("GKU 2", gedungTerdekat(Koordinat(1.2, 2.4), gedung))

    @Test
    fun peta_kosong_mengembalikan_null() = assertNull(gedungTerdekat(Koordinat(0.0, 0.0), emptyMap()))
}
