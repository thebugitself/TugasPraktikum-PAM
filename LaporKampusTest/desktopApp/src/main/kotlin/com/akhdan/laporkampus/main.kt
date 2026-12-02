package com.akhdan.laporkampus

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.akhdan.laporkampus.di.KunciGemini
import com.akhdan.laporkampus.platform.Pemberitahu
import com.akhdan.laporkampus.platform.PemberitahuDesktop
import org.koin.dsl.module

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "LaporKampus") {
        App(modulPlatform = module {
            single<Pemberitahu> { PemberitahuDesktop() }
            single { KunciGemini(System.getenv("GEMINI_API_KEY") ?: "") }
        })
    }
}
