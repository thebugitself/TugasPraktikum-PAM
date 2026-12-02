package com.akhdan.laporkampus.ai

import com.akhdan.laporkampus.domain.GEDUNG_KAMPUS

// Ditulis SATU kali: dipakai di form, di prompt, dan di skema.
val KATEGORI = listOf("AC", "Listrik", "Elektronik kelas", "Bangunan", "Air", "Perabot")
val GEDUNG = GEDUNG_KAMPUS.keys.toList() + "Tidak disebut"
val URGENSI = listOf("Rendah", "Sedang", "Tinggi")
