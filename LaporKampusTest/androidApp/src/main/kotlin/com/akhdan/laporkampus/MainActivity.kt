package com.akhdan.laporkampus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.akhdan.laporkampus.di.KunciGemini
import com.akhdan.laporkampus.platform.Pemberitahu
import com.akhdan.laporkampus.platform.PemberitahuAndroid
import org.koin.dsl.module

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(modulPlatform = module {
                single<Pemberitahu> { PemberitahuAndroid(applicationContext) }
                single { KunciGemini(BuildConfig.GEMINI_API_KEY) }
            })
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}