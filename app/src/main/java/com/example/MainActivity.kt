package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.AppContainer
import com.example.ui.CoinPathApp
import com.example.ui.theme.CoinPathTheme
import com.example.util.NotificationHelper

class MainActivity : ComponentActivity() {
    private lateinit var container: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)
        container = AppContainer(applicationContext)

        setContent {
            CoinPathTheme {
                CoinPathApp(container = container)
            }
        }
    }
}
