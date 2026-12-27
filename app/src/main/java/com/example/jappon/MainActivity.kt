package com.example.jappon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.jappon.ui.AppScreen
import com.example.jappon.ui.MainViewModel
import com.example.jappon.ui.screens.draw.DrawRoute
import com.example.jappon.ui.screens.home.HomeRoute
import com.example.jappon.ui.screens.read.ReadRoute
import com.example.jappon.ui.theme.JapponTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JapponTheme {
                JapponApp()
            }
        }
    }
}

@Composable
private fun JapponApp(
    mainViewModel: MainViewModel = viewModel()
) {
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.currentScreen != AppScreen.Home) {
        mainViewModel.navigateBack()
    }

    AnimatedContent(
        targetState = uiState.currentScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            AppScreen.Home -> {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HomeRoute(
                        onReadClick = { mainViewModel.navigateTo(AppScreen.Read) },
                        onDrawClick = { mainViewModel.navigateTo(AppScreen.Draw) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }

            AppScreen.Read -> {
                ReadRoute(
                    sessionId = uiState.readSessionId,
                    onBackClick = mainViewModel::navigateBack
                )
            }

            AppScreen.Draw -> {
                DrawRoute(
                    sessionId = uiState.drawSessionId,
                    onBackClick = mainViewModel::navigateBack
                )
            }
        }
    }
}
