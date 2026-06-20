package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.database.MathAppDatabase
import com.example.data.repository.MathRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.MainViewModelFactory
import com.example.viewmodel.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-Edge full bleeding margins
        enableEdgeToEdge()

        // Room and Repository Initializations
        val database = MathAppDatabase.getDatabase(applicationContext)
        val repository = MathRepository(database.userProfileDao(), database.completedProblemDao())
        
        // ViewModel Setup
        val viewModel = ViewModelProvider(
            this, 
            MainViewModelFactory(repository)
        )[MainViewModel::class.java]

        setContent {
            MyApplicationTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()

                // Safe Back Button INTERCEPTOR layout
                BackHandler(enabled = currentScreen != Screen.Dashboard) {
                    viewModel.navigateTo(Screen.Dashboard)
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BoxWithScreenSlider(
                        viewModel = viewModel,
                        screen = currentScreen,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun BoxWithScreenSlider(
    viewModel: MainViewModel,
    screen: Screen,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Box(modifier = modifier.fillMaxSize()) {
        Crossfade(targetState = screen, label = "ScreenTransitionCrossfader") { targetScreen ->
            when (targetScreen) {
                Screen.Dashboard -> DashboardScreen(viewModel)
                Screen.EarlyNumeracy -> EarlyNumeracyScreen(viewModel)
                Screen.SpeedPalace -> SpeedPalaceScreen(viewModel)
                Screen.OlympiadArena -> OlympiadArenaScreen(viewModel)
                Screen.AbacusSandbox -> AbacusSandboxScreen(viewModel)
                Screen.MentalMath -> MentalMathScreen(viewModel)
                Screen.Profile -> ProfileScreen(viewModel)
            }
        }
    }
}
