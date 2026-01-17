package com.mustafa.mycoffeeshopapp.ui.screen.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mustafa.mycoffeeshopapp.data.model.CartItem
import com.mustafa.mycoffeeshopapp.ui.viewmodel.OrderViewModel
import com.mustafa.mycoffeeshopapp.ui.viewmodel.CartViewModel
import com.mustafa.mycoffeeshopapp.ui.viewmodel.AuthViewModel
import androidx.compose.material3.AlertDialog
import kotlinx.coroutines.launch
import java.util.Locale

enum class PaymentMethod {
    CREDIT_CARD,
    DEBIT_CARD,
    PAYPAL,
    APPLE_PAY,
    CASH
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onNavigateBack: () -> Unit,
    onOrderPlaced: () -> Unit,
    cartItems: List<CartItem>,
    totalPrice: Double,
    orderViewModel: OrderViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    var selectedPaymentMethod by remember { mutableStateOf<PaymentMethod?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    val orderUiState by orderViewModel.uiState.collectAsStateWithLifecycle()
    val userId = authViewModel.uiState.value.user?.id

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(orderUiState.errorMessage) {
        orderUiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(message = msg)
            orderViewModel.clearError()
        }
    }

    // Calculate tax (13%) and total
    val subtotal = totalPrice
    val taxRate = 0.13
    val tax = subtotal * taxRate
    val totalWithTax = subtotal + tax
    
    val paymentMethods = listOf(
        PaymentMethod.CREDIT_CARD to "Credit Card",
        PaymentMethod.DEBIT_CARD to "Debit Card",
        PaymentMethod.PAYPAL to "PayPal",
        PaymentMethod.APPLE_PAY to "Apple Pay",
        PaymentMethod.CASH to "Cash on Delivery"
    )
    // Show dialog after a successful order. We'll let the user confirm and then
    // clear the cart + navigate to Orders (more professional and avoids "instant" jumps).
    LaunchedEffect(orderUiState.orderJustCreated) {
        if (orderUiState.orderJustCreated) {
            showSuccessDialog = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                Box(modifier = Modifier.fillMaxWidth().height(32.dp).background(MaterialTheme.colorScheme.primary))
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                    title = { Text("Checkout", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Order Summary Section
                item {
                    OrderSummaryCard(
                        cartItems = cartItems,
                        subtotal = subtotal,
                        tax = tax,
                        totalPrice = totalWithTax
                    )
                }

                // Payment Method Section
                item {
                    PaymentMethodSection(
                        paymentMethods = paymentMethods,
                        selectedMethod = selectedPaymentMethod,
                        onMethodSelected = { selectedPaymentMethod = it }
                    )
                }

                // Payment Details (if credit/debit card selected)
                if (selectedPaymentMethod == PaymentMethod.CREDIT_CARD || selectedPaymentMethod == PaymentMethod.DEBIT_CARD) {
                    item {
                        PaymentDetailsCard()
                    }
                }
            }

            // Place Order Button
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                shadowElevation = 10.dp
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Subtotal", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "$${String.format(Locale.US, "%.2f", subtotal)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text("Tax (13%)", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "$${String.format(Locale.US, "%.2f", tax)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Text("Total Amount", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "$${String.format(Locale.US, "%.2f", totalWithTax)}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            if (selectedPaymentMethod != null && userId != null && cartItems.isNotEmpty() && !orderUiState.isLoading) {
                                orderViewModel.createOrder(
                                    userId = userId,
                                    cartItems = cartItems,
                                    totalPrice = totalWithTax
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(16.dp),
                        enabled = selectedPaymentMethod != null && userId != null && cartItems.isNotEmpty() && !orderUiState.isLoading
                    ) {
                        if (orderUiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                "Complete Payment",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    
                    if (orderUiState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = orderUiState.errorMessage ?: "",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }

                    if (selectedPaymentMethod == null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Please select a payment method",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
        
        // Success Dialog
        if (showSuccessDialog) {
            PaymentSuccessDialog(
                onViewOrders = {
                    // Clear cart, reset the one-shot flag, then navigate.
                    scope.launch {
                        userId?.let { cartViewModel.clearCart(it) }
                        orderViewModel.consumeOrderCreated()
                        showSuccessDialog = false
                        onOrderPlaced()
                    }
                },
                onDismiss = {
                    // If they dismiss, keep them on checkout (order is still created).
                    // They can go to Orders manually.
                    orderViewModel.consumeOrderCreated()
                    showSuccessDialog = false
                }
            )
        }
    }
}

@Composable
fun PaymentSuccessDialog(
    onViewOrders: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = "Success",
                tint = MaterialTheme.colorScheme.tertiary
            )
        },
        title = {
            Text(
                text = "Payment successful",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Text(
                text = "Your order has been successfully paid and placed. You can view it in your order history.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(onClick = onViewOrders) {
                Text("View orders")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Continue shopping")
            }
        }
    )
}

@Composable
fun OrderSummaryCard(cartItems: List<CartItem>, subtotal: Double, tax: Double, totalPrice: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Order Summary",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            cartItems.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${item.quantity}x ${item.menuItemName}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (item.size.isNotEmpty()) {
                            Text(
                                "Size: ${item.size}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        "$${String.format(Locale.US, "%.2f", item.totalPrice)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (item != cartItems.last()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))
            
            // Subtotal
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Subtotal",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "$${String.format(Locale.US, "%.2f", subtotal)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Tax
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Tax (13%)",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "$${String.format(Locale.US, "%.2f", tax)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            
            // Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Total",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "$${String.format(Locale.US, "%.2f", totalPrice)}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun PaymentMethodSection(
    paymentMethods: List<Pair<PaymentMethod, String>>,
    selectedMethod: PaymentMethod?,
    onMethodSelected: (PaymentMethod) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Payment Method",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            paymentMethods.forEach { (method, label) ->
                PaymentMethodOption(
                    method = method,
                    label = label,
                    isSelected = selectedMethod == method,
                    onClick = { onMethodSelected(method) }
                )
                if (method != paymentMethods.last().first) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun PaymentMethodOption(
    method: PaymentMethod,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val icon = when (method) {
        PaymentMethod.CREDIT_CARD -> Icons.Default.CreditCard
        PaymentMethod.DEBIT_CARD -> Icons.Default.AccountBalance
        PaymentMethod.PAYPAL -> Icons.Default.AccountCircle
        PaymentMethod.APPLE_PAY -> Icons.Default.Smartphone
        PaymentMethod.CASH -> Icons.Default.AttachMoney
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) {
            androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    label,
                    fontSize = 16.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun PaymentDetailsCard() {
    var cardNumber by remember { mutableStateOf("") }
    var cardHolder by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Card Details",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedTextField(
                value = cardNumber,
                onValueChange = { if (it.length <= 19) cardNumber = it },
                label = { Text("Card Number") },
                placeholder = { Text("1234 5678 9012 3456") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null) }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedTextField(
                value = cardHolder,
                onValueChange = { cardHolder = it },
                label = { Text("Card Holder Name") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { if (it.length <= 5) expiryDate = it },
                    label = { Text("MM/YY") },
                    placeholder = { Text("12/25") },
                    modifier = Modifier.weight(1f),
                    leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                
                OutlinedTextField(
                    value = cvv,
                    onValueChange = { if (it.length <= 3) cvv = it },
                    label = { Text("CVV") },
                    placeholder = { Text("123") },
                    modifier = Modifier.weight(1f),
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }
        }
    }
}
