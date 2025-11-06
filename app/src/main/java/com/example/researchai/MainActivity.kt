package com.example.researchai

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.researchai.ui.screens.ApiKeyScreen
import com.example.researchai.ui.screens.HistoryScreen
import com.example.researchai.ui.screens.HomeScreen
import com.example.researchai.ui.screens.ResultsScreen
import com.example.researchai.ui.screens.SettingsScreen
import com.example.researchai.ui.theme.ResearchAITheme
import com.example.researchai.ui.viewmodel.ResearchViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            Log.e("ResearchAI", "Uncaught exception", throwable)
        }
        
        try {
            setContent {
                ResearchAITheme {
                    ResearchAINavHost()
                }
            }
        } catch (e: Exception) {
            Log.e("ResearchAI", "Error in setContent", e)
            setContent {
                androidx.compose.material3.Text("An unexpected error occurred. Please restart the app.")
            }
        }
    }
}

@Composable
fun ResearchAINavHost() {
    val navController = rememberNavController()
    val viewModel: ResearchViewModel = viewModel()
    
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                navController = navController
            )
        }
        composable(
            "results/{query}",
            arguments = listOf(navArgument("query") { type = NavType.StringType })
        ) { backStackEntry ->
            val query = backStackEntry.arguments?.getString("query") ?: ""
            ResultsScreen(
                query = query,
                viewModel = viewModel,
                navController = navController
            )
        }
        composable("history") {
            HistoryScreen(
                viewModel = viewModel,
                navController = navController
            )
        }
        composable("settings") {
            SettingsScreen(navController = navController)
        }
        composable("apiKeys") {
            ApiKeyScreen()
        }
    }
}
