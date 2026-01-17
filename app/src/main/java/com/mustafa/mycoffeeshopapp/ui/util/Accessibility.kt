package com.mustafa.mycoffeeshopapp.ui.util

import androidx.compose.ui.Modifier // FIX: Added missing import
import androidx.compose.ui.semantics.*
import java.util.Locale // Added for safe string formatting

/**
 * Accessibility helper functions for better TalkBack support
 */

/**
 * Add semantic description for menu items
 */
fun Modifier.menuItemSemantics(
    name: String,
    price: Double,
    description: String? = null
): Modifier {
    val contentDescription = buildString {
        append("$name. ")
        append("Price: $${String.format(Locale.US, "%.2f", price)}. ")
        description?.let { append("$it. ") }
    }
    return this.semantics {
        this.contentDescription = contentDescription
        this.role = Role.Button
    }
}

/**
 * Add semantic description for cart items
 */
fun Modifier.cartItemSemantics(
    name: String,
    quantity: Int,
    price: Double
): Modifier {
    val contentDescription = buildString {
        append("$name. ")
        append("Quantity: $quantity. ")
        append("Total: $${String.format(Locale.US, "%.2f", price)}. ")
    }
    return this.semantics {
        this.contentDescription = contentDescription
    }
}

/**
 * Add semantic description for order items
 */
fun Modifier.orderItemSemantics(
    orderNumber: String,
    status: String,
    total: Double
): Modifier {
    val contentDescription = buildString {
        append("Order number: $orderNumber. ")
        append("Status: $status. ")
        append("Total: $${String.format(Locale.US, "%.2f", total)}. ")
    }
    return this.semantics {
        this.contentDescription = contentDescription
    }
}

/**
 * Add semantic description for buttons
 */
fun Modifier.buttonSemantics(
    label: String,
    state: String? = null
): Modifier {
    val contentDescription = buildString {
        append(label)
        state?.let { append(". Current state: $it") }
    }
    return this.semantics {
        this.contentDescription = contentDescription
        this.role = Role.Button
    }
}

/**
 * Add heading semantics for screen titles
 */
fun Modifier.headingSemantics(): Modifier {
    return this.semantics {
        this.heading()
    }
}

/**
 * Add state description for interactive elements
 */
fun Modifier.stateDescription(description: String): Modifier {
    return this.semantics {
        this.stateDescription = description
    }
}