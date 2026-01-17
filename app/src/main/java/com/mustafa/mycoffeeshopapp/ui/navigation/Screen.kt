package com.mustafa.mycoffeeshopapp.ui.navigation

/**
 * Central place for all navigation routes.
 *
 * MainActivity imports [Screen] directly, so it must live in this package.
 */
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Home : Screen("home")
    object Cart : Screen("cart")
    object Checkout : Screen("checkout")
    object AIChat : Screen("ai_chat")
    object Orders : Screen("orders")
    object Recommendations : Screen("recommendations")
}
