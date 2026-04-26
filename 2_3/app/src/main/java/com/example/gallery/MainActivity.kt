package com.example.gallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gallery.ui.theme.GalleryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val themePreferences = ThemePreferences(applicationContext)

        setContent {
            val darkTheme by themePreferences.darkTheme.collectAsState()

            GalleryTheme(darkTheme = darkTheme) {
                val navController = rememberNavController()
                val viewModel: GalleryViewModel = viewModel(
                    factory = GalleryViewModelFactory(applicationContext)
                )

                NavHost(
                    navController = navController,
                    startDestination = "gallery"
                ) {
                    composable("gallery") {
                        GalleryScreen(
                            navController = navController,
                            viewModel = viewModel,
                            themePreferences = themePreferences
                        )
                    }
                    composable(
                        route = "photo_view/{encodedPath}",
                        arguments = listOf(androidx.navigation.navArgument("encodedPath") {
                            type = androidx.navigation.NavType.StringType
                        })
                    ) { backStack ->
                        val decodedPath = android.net.Uri.decode(
                            backStack.arguments?.getString("encodedPath") ?: ""
                        )
                        PhotoViewScreen(
                            filePath = decodedPath,
                            navController = navController,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

