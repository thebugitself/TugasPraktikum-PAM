package com.akhdan.laporkampus

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.akhdan.laporkampus.platform.PemberitahuDesktop

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "LaporKampus") {
        App(pemberitahu = PemberitahuDesktop(), kunciGemini = System.getenv("GEMINI_API_KEY") ?: "")
    }
}
