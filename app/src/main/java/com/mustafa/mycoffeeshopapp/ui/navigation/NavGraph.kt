package com.mustafa.mycoffeeshopapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.mustafa.mycoffeeshopapp.ui.screen.auth.LoginScreen
import com.mustafa.mycoffeeshopapp.ui.screen.auth.SignUpScreen
import com.mustafa.mycoffeeshopapp.ui.screen.cart.CartScreen
import com.mustafa.mycoffeeshopapp.ui.screen.chat.AIChatScreen
import com.mustafa.mycoffeeshopapp.ui.screen.checkout.CheckoutScreen
import com.mustafa.mycoffeeshopapp.ui.screen.home.HomeScreen
import com.mustafa.mycoffeeshopapp.ui.screen.orders.OrderHistoryScreen
import com.mustafa.mycoffeeshopapp.ui.screen.recommendations.RecommendationsScreen
import com.mustafa.mycoffeeshopapp.ui.viewmodel.AuthViewModel
import com.mustafa.mycoffeeshopapp.ui.viewmodel.CartViewModel
import com.mustafa.mycoffeeshopapp.ui.viewmodel.OrderViewModel

/**
 * App navigation graph.
 *
 * Important: Checkout must see the SAME cart state as Cart.
 * With Hilt + Navigation, each destination can get its own ViewModel instance.
 * To prevent Checkout showing $0.00, we scope CartViewModel to the Cart back stack entry
 * and reuse it in Checkout.
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // --- LOGIN ---
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                viewModel = hiltViewModel<AuthViewModel>()
            )
        }

        // --- SIGN UP ---
        composable(Screen.SignUp.route) {
            SignUpScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                viewModel = hiltViewModel<AuthViewModel>()
            )
        }

        // --- HOME ---
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToCart = { navController.navigate(Screen.Cart.route) },
                onNavigateToChat = { navController.navigate(Screen.AIChat.route) },
                onNavigateToOrders = { navController.navigate(Screen.Orders.route) },
                onNavigateToRecommendations = { navController.navigate(Screen.Recommendations.route) },
                onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // --- CART ---
        composable(Screen.Cart.route) {
            CartScreen(
                onNavigateBack = { navController.popBackStack() },
                onCheckout = { navController.navigate(Screen.Checkout.route) },
                viewModel = hiltViewModel<CartViewModel>()
            )
        }

        // --- CHECKOUT ---
        composable(Screen.Checkout.route) { backStackEntry ->
            // Reuse the Cart back stack entry so Checkout shares the same CartViewModel instance.
            val cartEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Cart.route)
            }
            val cartViewModel: CartViewModel = hiltViewModel(cartEntry)
            val cartUiState by cartViewModel.uiState.collectAsStateWithLifecycle()

            CheckoutScreen(
                onNavigateBack = { navController.popBackStack() },
                onOrderPlaced = {
                    navController.navigate(Screen.Orders.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                cartItems = cartUiState.cartItems,
                totalPrice = cartUiState.totalPrice,
                orderViewModel = hiltViewModel<OrderViewModel>(),
                cartViewModel = cartViewModel,
                authViewModel = hiltViewModel<AuthViewModel>()
            )
        }

        // --- AI CHAT ---
        composable(Screen.AIChat.route) {
            AIChatScreen(onNavigateBack = { navController.popBackStack() })
        }

        // --- ORDERS ---
        composable(Screen.Orders.route) {
            OrderHistoryScreen(onNavigateBack = { navController.popBackStack() })
        }

        // --- RECOMMENDATIONS ---
        composable(Screen.Recommendations.route) {
            RecommendationsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
