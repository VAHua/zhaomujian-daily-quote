package io.vahuaer.word

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.vahuaer.word.ui.AWordRoot
import io.vahuaer.word.ui.theme.AWordTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AWordTheme {
                AWordRoot()
            }
        }
    }
}
