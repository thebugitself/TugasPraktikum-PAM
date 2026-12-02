package com.akhdan.laporkampus

import androidx.compose.ui.window.ComposeUIViewController
import com.akhdan.laporkampus.di.KunciGemini
import com.akhdan.laporkampus.platform.Pemberitahu
import com.akhdan.laporkampus.platform.PemberitahuIos
import org.koin.dsl.module

fun MainViewController() = ComposeUIViewController {
    App(modulPlatform = module {
        single<Pemberitahu> { PemberitahuIos() }
        single { KunciGemini("") }
    })
}
