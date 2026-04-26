package com.example.todolist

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
import com.example.todolist.ui.theme.TodoListTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val application = applicationContext as TodoApplication
            val viewModel: TodoViewModel = viewModel(
                factory = TodoViewModelFactory(
                    repository = application.todoRepository,
                    preferences = application.todoPreferences,
                    context = applicationContext
                )
            )

            val darkTheme by viewModel.darkTheme.collectAsState()

            TodoListTheme(darkTheme = darkTheme) {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "todo_list"
                ) {
                    composable("todo_list") {
                        TodoListScreen(navController = navController, viewModel = viewModel)
                    }
                    composable(
                        route = "todo_edit?todoId={todoId}",
                        arguments = listOf(androidx.navigation.navArgument("todoId") {
                            type = androidx.navigation.NavType.IntType
                            defaultValue = -1
                        })
                    ) { backStack ->
                        TodoEditScreen(
                            todoId = backStack.arguments?.getInt("todoId") ?: -1,
                            navController = navController,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}
