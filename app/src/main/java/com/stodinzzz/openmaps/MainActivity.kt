package com.stodinzzz.openmaps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.stodinzzz.openmaps.designsystem.theme.OpenMapsTheme
import com.stodinzzz.openmaps.ui.home.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OpenMapsTheme {
                HomeScreen()
            }
        }
    }
}
