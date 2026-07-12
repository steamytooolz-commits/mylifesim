package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.screens.MainGameScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    // Instantiate GameViewModel directly using ViewModelProvider
    val viewModel = ViewModelProvider(this)[GameViewModel::class.java]

    setContent {
      MyApplicationTheme {
        MainGameScreen(viewModel = viewModel)
      }
    }
  }
}
