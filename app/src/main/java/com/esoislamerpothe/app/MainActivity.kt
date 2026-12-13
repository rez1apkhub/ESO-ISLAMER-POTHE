package com.esoislamerpothe.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.esoislamerpothe.app.navigation.AppRoot
import com.esoislamerpothe.app.ui.theme.EsoIslamerPotheTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EsoIslamerPotheTheme {
                AppRoot()
            }
        }
    }
}
