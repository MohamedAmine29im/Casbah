package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.GameViewModel
import com.example.ui.screens.MainMenuScreen
import com.example.ui.theme.CasbahEscapeTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CasbahEscapeTheme {
        val viewModel: GameViewModel = viewModel()
        val currentLevelId by viewModel.currentLevelId.collectAsStateWithLifecycle()

        Scaffold(
          modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
          if (currentLevelId != null) {
            GamePlayScreen(
              viewModel = viewModel,
              modifier = Modifier
                .padding(innerPadding)
                .safeDrawingPadding()
            )
          } else {
            MainMenuScreen(
              viewModel = viewModel,
              modifier = Modifier
                .padding(innerPadding)
                .safeDrawingPadding()
            )
          }
        }
      }
    }
  }
}

