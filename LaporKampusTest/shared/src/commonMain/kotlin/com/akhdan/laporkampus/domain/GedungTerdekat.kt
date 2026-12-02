package com.akhdan.laporkampus.domain

import com.akhdan.laporkampus.platform.Koordinat
import kotlin.math.pow

/**
 * Gedung dengan jarak terkecil. Selisih kuadrat lintang dan bujur sudah cukup untuk
 * membandingkan jarak sependek area kampus (hasilnya bukan meter). Murni commonMain,
 * jadi bisa diuji tanpa GPS.
 */
fun gedungTerdekat(posisi: Koordinat, gedung: Map<String, Koordinat>): String? =
    gedung.minByOrNull { (_, g) ->
        (g.lat - posisi.lat).pow(2) + (g.lon - posisi.lon).pow(2)
    }?.key

/** Koordinat contoh sekitar ITERA. Ganti dengan koordinat dari peta bila perlu. */
val GEDUNG_KAMPUS = mapOf(
    "GKU 1" to Koordinat(-5.3586, 105.3128),
    "GKU 2" to Koordinat(-5.3592, 105.3141),
    "Labtek 1" to Koordinat(-5.3578, 105.3150),
    "Labtek 3" to Koordinat(-5.3570, 105.3156),
    "Perpustakaan" to Koordinat(-5.3574, 105.3121),
)
