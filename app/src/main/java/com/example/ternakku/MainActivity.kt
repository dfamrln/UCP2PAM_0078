package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakku.ui.theme.TernakkuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakkuTheme {
                // Setiap halaman punya Scaffold sendiri, jadi tidak dibungkus Scaffold lagi di sini.
                TernakApp()
            }
        }
    }
}
