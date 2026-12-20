package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.BananabotScreen
import com.example.ui.BananabotViewModel
import com.example.ui.theme.BananabotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations.
        configureAppCheck(this, intent)

        // STEP 2: Enable dark-icon-light-content edge-to-edge matching Bananabot's warm obsidian canvas.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )

        // STEP 3: Render Bananabot 5.0 UI.
        setContent {
            BananabotTheme {
                val bananabotViewModel: BananabotViewModel = viewModel()
                BananabotScreen(viewModel = bananabotViewModel)
            }
        }
    }
}
