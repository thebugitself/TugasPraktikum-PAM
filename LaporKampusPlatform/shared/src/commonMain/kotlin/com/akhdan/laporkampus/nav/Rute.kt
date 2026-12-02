package com.akhdan.laporkampus.nav

import kotlinx.serialization.Serializable

@Serializable object RuteBeranda
@Serializable data class RuteDetail(val id: Int)
@Serializable object RuteForm
@Serializable object RuteAsisten
@Serializable object RuteProfil

/** Rute tambahan untuk membuka hands-on P5 dari tab Profil. */
@Serializable data class RuteLatihan(val nomor: Int)
