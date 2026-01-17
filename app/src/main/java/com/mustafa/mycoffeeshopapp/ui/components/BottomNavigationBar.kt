package com.mustafa.mycoffeeshopapp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home", "Home", Icons.Default.Home)
    object Recommendations : BottomNavItem("recommendations", "AI", Icons.Default.Star)
    object Chat : BottomNavItem("ai_chat", "Chat", Icons.Default.Chat)
    object Orders : BottomNavItem("orders", "Orders", Icons.Default.History)
    object Cart : BottomNavItem("cart", "Cart", Icons.Default.ShoppingCart)
}

@Composable
fun CoffeeShopBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    cartItemCount: Int = 0
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Recommendations,
        BottomNavItem.Chat,
        BottomNavItem.Orders,
        BottomNavItem.Cart
    )

    val cs = MaterialTheme.colorScheme

    NavigationBar(
        containerColor = cs.surface,
        contentColor = cs.onSurface
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route

            NavigationBarItem(
                icon = {
                    if (item == BottomNavItem.Cart && cartItemCount > 0) {
                        BadgedBox(badge = { Badge { Text(cartItemCount.toString()) } }) {
                            Icon(item.icon, contentDescription = item.title)
                        }
                    } else {
                        Icon(item.icon, contentDescription = item.title)
                    }
                },
                label = { Text(item.title, style = MaterialTheme.typography.labelSmall) },
                selected = selected,
                onClick = { onNavigate(item.route) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = cs.primary,
                    selectedTextColor = cs.primary,
                    indicatorColor = cs.secondaryContainer,
                    unselectedIconColor = cs.onSurfaceVariant,
                    unselectedTextColor = cs.onSurfaceVariant
                )
            )
        }
    }
}
