package com.akhdan.laporkampus

import androidx.compose.ui.window.ComposeUIViewController
import com.akhdan.laporkampus.platform.PemberitahuIos

fun MainViewController() = ComposeUIViewController { App(pemberitahu = PemberitahuIos()) }
