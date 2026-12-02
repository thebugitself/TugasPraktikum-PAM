package com.akhdan.laporkampus

import androidx.compose.ui.window.ComposeUIViewController
import com.akhdan.laporkampus.data.DriverFactory

fun MainViewController() = ComposeUIViewController { App(driverFactory = DriverFactory()) }
