package com.mustafa.mycoffeeshopapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.mustafa.mycoffeeshopapp.ui.navigation.NavGraph
import com.mustafa.mycoffeeshopapp.ui.navigation.Screen
import com.mustafa.mycoffeeshopapp.ui.theme.CoffeeShopTheme
import com.mustafa.mycoffeeshopapp.ui.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 1. Install Splash Screen BEFORE super.onCreate()
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)
        
        setContent {
            CoffeeShopTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = hiltViewModel()

                    // 3. Collect the UI state safely
                    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

                    // Keep the splash screen up while we determine the initial auth state.
                    splashScreen.setKeepOnScreenCondition { authState.isLoading }

                    // Navigate when auth state changes, without rebuilding the whole NavHost.
                    LaunchedEffect(authState.isAuthenticated, authState.isLoading) {
                        if (!authState.isLoading) {
                            val target = if (authState.isAuthenticated) Screen.Home.route else Screen.Login.route
                            navController.navigate(target) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }

                    // 5. Provide navigation graph
                    NavGraph(
                        navController = navController,
                        startDestination = Screen.Login.route
                    )
                }
            }
        }
    }
}