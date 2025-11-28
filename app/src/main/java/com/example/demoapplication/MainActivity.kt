package com.example.demoapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.demoapplication.data.UserPreferencesRepository
import com.example.demoapplication.navigation.Screen
import com.example.demoapplication.ui.HomeScreen
import com.example.demoapplication.ui.LoginScreen
import com.example.demoapplication.ui.LoginViewModel
import com.example.demoapplication.ui.LoginViewModelFactory
import com.example.demoapplication.ui.MainViewModel
import com.example.demoapplication.ui.theme.DemoApplicationTheme

class MainActivity : ComponentActivity() {
    private lateinit var userPreferencesRepository: UserPreferencesRepository
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userPreferencesRepository = UserPreferencesRepository(this)
        setContent {
            DemoApplicationTheme {
                MyApp(userPreferencesRepository, mainViewModel)
            }
        }
    }
}

@Composable
fun MyApp(userPreferencesRepository: UserPreferencesRepository, mainViewModel: MainViewModel) {
    val navController = rememberNavController()
    val loginViewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(userPreferencesRepository)
    )
    val uiState by loginViewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        val startDestination = if (uiState.isLoggedIn) Screen.Home.route else Screen.Login.route

        NavHost(navController = navController, startDestination = startDestination) {
            composable(Screen.Login.route) {
                LoginScreen(onLoginSuccess = { loginViewModel.login() })
            }
            composable(Screen.Home.route) {
                HomeScreen(onLogout = { loginViewModel.logout() }, mainViewModel = mainViewModel)
            }
        }
    }

    LaunchedEffect(uiState.isLoggedIn) {
        if (!uiState.isLoading) {
            val route = if (uiState.isLoggedIn) Screen.Home.route else Screen.Login.route
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = true
                }
            }
        }
    }
}