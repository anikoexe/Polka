package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import coil.Coil
import coil.ImageLoader
import com.example.data.POLKA_USER_AGENT
import com.example.data.configureAppCheck
import com.example.ui.PolkaAppRoot
import okhttp3.OkHttpClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        // Configure Coil with a proper User-Agent header so Wikimedia, Open Library & Google Books covers load reliably
        val okHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", POLKA_USER_AGENT)
                    .build()
                chain.proceed(req)
            }
            .followRedirects(true)
            .build()
        Coil.setImageLoader(
            ImageLoader.Builder(this)
                .okHttpClient(okHttp)
                .crossfade(true)
                .build()
        )

        enableEdgeToEdge()
        setContent {
            PolkaAppRoot()
        }
    }
}
