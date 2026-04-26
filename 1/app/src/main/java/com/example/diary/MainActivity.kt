package com.example.diary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.diary.ui.theme.DiaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val themePreferences = ThemePreferences(applicationContext)

        setContent {
            val darkTheme by themePreferences.darkTheme.collectAsState()

            DiaryTheme(darkTheme = darkTheme) {
                val navController = rememberNavController()
                val viewModel: DiaryViewModel = viewModel(
                    factory = DiaryViewModelFactory(applicationContext)
                )

                NavHost(
                    navController = navController,
                    startDestination = "diary_list"
                ) {
                    composable("diary_list") {
                        DiaryListScreen(
                            navController = navController,
                            viewModel = viewModel,
                            themePreferences = themePreferences
                        )
                    }
                    composable(
                        route = "diary_edit?filename={filename}",
                        arguments = listOf(
                            androidx.navigation.navArgument("filename") {
                                type = androidx.navigation.NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->
                        DiaryEditScreen(
                            filename = backStackEntry.arguments?.getString("filename"),
                            navController = navController,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

