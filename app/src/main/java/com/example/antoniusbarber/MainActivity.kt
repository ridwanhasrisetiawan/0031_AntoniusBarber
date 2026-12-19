package com.example.antoniusbarber

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.antoniusbarber.ui.navigation.AntoniusBarberApp
import com.example.antoniusbarber.ui.theme.AntoniusBarberTheme

/**
 * Activity utama. Isinya sengaja dibuat minimal:
 * seluruh tampilan ada di paket ui/, state ada di viewmodel/.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AntoniusBarberTheme {
                AntoniusBarberApp()
            }
        }
    }
}
