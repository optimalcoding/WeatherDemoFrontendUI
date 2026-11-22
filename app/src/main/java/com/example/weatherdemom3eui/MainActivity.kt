package com.example.weatherdemom3eui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherdemom3eui.ui.components.BentoGridScreen
import com.example.weatherdemom3eui.ui.theme.WeatherDemoM3EUITheme
import com.example.weatherdemom3eui.ui.viewmodel.WeatherUiState
import com.example.weatherdemom3eui.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherDemoM3EUITheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        val weatherViewModel: WeatherViewModel = viewModel()
                    val state by weatherViewModel.uiState.collectAsState()

                    when (val current = state) {
                        is WeatherUiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        is WeatherUiState.Success -> {
                            BentoGridScreen(
                                weather = current.data,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        is WeatherUiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Error: ${current.message}",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
