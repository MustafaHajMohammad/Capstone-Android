package com.mustafa.mycoffeeshopapp.ui.screen.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mustafa.mycoffeeshopapp.data.model.MenuItem
import com.mustafa.mycoffeeshopapp.ui.components.BottomNavItem
import com.mustafa.mycoffeeshopapp.ui.components.CoffeeShopBottomNavigation
import com.mustafa.mycoffeeshopapp.ui.components.ModifiersDialog
import com.mustafa.mycoffeeshopapp.ui.viewmodel.AuthViewModel
import com.mustafa.mycoffeeshopapp.ui.viewmodel.CartViewModel
import com.mustafa.mycoffeeshopapp.ui.viewmodel.MenuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToCart: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToRecommendations: () -> Unit,
    onSignOut: () -> Unit,
    currentRoute: String = BottomNavItem.Home.route,
    menuViewModel: MenuViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val menuState by menuViewModel.uiState.collectAsStateWithLifecycle()
    val cartState by cartViewModel.uiState.collectAsStateWithLifecycle()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Coffee", "Tea", "Pastry", "Cold Drinks")
    var showModifiersDialog by remember { mutableStateOf<MenuItem?>(null) }

    val currentUserId = authState.user?.id
    val cartCount = cartState.cartItems.sumOf { it.quantity }

    val cs = MaterialTheme.colorScheme

    Scaffold(
        containerColor = cs.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = cs.surface,
                    titleContentColor = cs.onSurface
                ),
                title = {
                    Column {
                        Text("Caffeina AI", fontWeight = FontWeight.Bold)
                        Text(
                            "AI-powered coffee experience",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToChat) {
                        Icon(Icons.Default.Chat, contentDescription = "AI Chat")
                    }
                    IconButton(onClick = onNavigateToCart) {
                        if (cartCount > 0) {
                            BadgedBox(badge = { Badge { Text(cartCount.toString()) } }) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                            }
                        } else {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                        }
                    }
                    IconButton(
                        onClick = {
                            authViewModel.signOut()
                            onSignOut()
                        }
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Sign out")
                    }
                }
            )
        },
        bottomBar = {
            CoffeeShopBottomNavigation(
                currentRoute = currentRoute,
                cartItemCount = cartCount,
                onNavigate = { route ->
                    when (route) {
                        BottomNavItem.Home.route -> Unit
                        BottomNavItem.Recommendations.route -> onNavigateToRecommendations()
                        BottomNavItem.Chat.route -> onNavigateToChat()
                        BottomNavItem.Orders.route -> onNavigateToOrders()
                        BottomNavItem.Cart.route -> onNavigateToCart()
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            FeatureBanner(
                onNavigateToChat = onNavigateToChat,
                onNavigateToRecommendations = onNavigateToRecommendations
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = category
                            menuViewModel.filterByCategory(if (category == "All") null else category)
                        },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cs.primary,
                            selectedLabelColor = cs.onPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            when {
                menuState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                menuState.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = menuState.errorMessage ?: "Something went wrong",
                                style = MaterialTheme.typography.bodyLarge,
                                color = cs.error
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { menuViewModel.refreshMenu() }) {
                                Text("Retry")
                            }
                        }
                    }
                }

                menuState.menuItems.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No items found",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Try another category.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(menuState.menuItems) { item ->
                            ProductCard(item) { showModifiersDialog = item }
                        }
                    }
                }
            }
        }
    }

    showModifiersDialog?.let { item ->
        ModifiersDialog(
            menuItem = item,
            onDismiss = { showModifiersDialog = null },
            onConfirm = { size, modifiers ->
                currentUserId?.let { cartViewModel.addItemToCart(item, size, modifiers, it) }
                showModifiersDialog = null
            }
        )
    }
}

@Composable
private fun ProductCard(item: MenuItem, onAdd: () -> Unit) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cs.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                color = cs.secondaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    // Show a different "image" per item name (simple + reliable, no assets needed)
                    Text(menuEmojiFor(item.name), fontSize = 30.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = cs.primary)
                Text(item.description, fontSize = 12.sp, color = cs.onSurfaceVariant, maxLines = 2)
                Text(
                    "$${String.format("%.2f", item.price)}",
                    color = cs.primary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }

            IconButton(onClick = onAdd) {
                Icon(Icons.Default.AddShoppingCart, contentDescription = "Add to cart", tint = cs.primary)
            }
        }
    }
}

/**
 * Simple per-item "image" mapping.
 * Later, you can replace this with real drawable resources or remote images.
 */
private fun menuEmojiFor(name: String): String {
    val n = name.lowercase()
    return when {
        "espresso" in n -> "☕"
        "cappuccino" in n -> "🥛"
        "latte" in n -> "🫖"
        "iced" in n || "cold" in n -> "🧊"
        "tea" in n || "matcha" in n -> "🍵"
        "croissant" in n || "pastry" in n -> "🥐"
        "muffin" in n -> "🧁"
        "donut" in n -> "🍩"
        "cookie" in n -> "🍪"
        "cake" in n -> "🍰"
        else -> "🍽️"
    }
}

@Composable
private fun FeatureBanner(
    onNavigateToChat: () -> Unit,
    onNavigateToRecommendations: () -> Unit
) {
    val cs = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = cs.primary),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("\u2728 AI Barista", color = cs.onPrimary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onNavigateToChat,
                    colors = ButtonDefaults.buttonColors(containerColor = cs.onPrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Chat", color = cs.primary)
                }
                Button(
                    onClick = onNavigateToRecommendations,
                    colors = ButtonDefaults.buttonColors(containerColor = cs.onPrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Recs", color = cs.primary)
                }
            }
        }
    }
}
