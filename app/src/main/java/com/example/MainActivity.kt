package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.EmfViewModel
import com.example.ui.EmfViewModelFactory
import com.example.ui.screens.AddSourceScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.MyApplicationTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    private val viewModel: EmfViewModel by viewModels {
        EmfViewModelFactory((application as EmfApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    
                    NavHost(navController = navController, startDestination = "dashboard") {
                        composable("dashboard") {
                            DashboardScreen(
                                uiState = uiState,
                                onAddSourceClick = { navController.navigate("add_source") },
                                onRemoveSource = { id -> viewModel.removeSource(id) },
                                onAddPreset = { viewModel.addPreset() }
                            )
                        }
                        composable("add_source") {
                            AddSourceScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onAddSource = { source -> viewModel.addSource(source) }
                            )
                        }
                    }
                }
            }
        }
    }
}
