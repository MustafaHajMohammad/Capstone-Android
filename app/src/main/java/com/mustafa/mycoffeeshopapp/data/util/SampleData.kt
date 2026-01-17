package com.mustafa.mycoffeeshopapp.data.util

import com.mustafa.mycoffeeshopapp.data.model.MenuItem
import com.mustafa.mycoffeeshopapp.data.model.Modifier
import com.mustafa.mycoffeeshopapp.data.model.ModifierType
import java.util.UUID

object SampleData {
    fun getSampleMenuItems(): List<MenuItem> {
        return listOf(
            MenuItem(
                id = UUID.randomUUID().toString(),
                name = "Espresso",
                description = "Strong and bold Italian coffee",
                price = 3.50,
                category = "Coffee",
                imageUrl = "",
                inStock = true,
                modifiers = listOf(
                    Modifier("milk", "Milk Type", ModifierType.MILK, listOf("Whole", "Skim", "Almond", "Oat", "Soy"), 0.0),
                    Modifier("sugar", "Sugar Level", ModifierType.SUGAR, listOf("None", "Low", "Medium", "High"), 0.0)
                ),
                availableSizes = listOf("Small", "Medium", "Large"),
                tags = listOf("hot", "caffeinated", "strong")
            ),
            MenuItem(
                id = UUID.randomUUID().toString(),
                name = "Cappuccino",
                description = "Espresso with steamed milk and foam",
                price = 4.50,
                category = "Coffee",
                imageUrl = "",
                inStock = true,
                modifiers = listOf(
                    Modifier("milk", "Milk Type", ModifierType.MILK, listOf("Whole", "Skim", "Almond", "Oat", "Soy"), 0.0),
                    Modifier("sugar", "Sugar Level", ModifierType.SUGAR, listOf("None", "Low", "Medium", "High"), 0.0)
                ),
                availableSizes = listOf("Small", "Medium", "Large"),
                tags = listOf("hot", "caffeinated", "milky")
            ),
            MenuItem(
                id = UUID.randomUUID().toString(),
                name = "Latte",
                description = "Smooth espresso with steamed milk",
                price = 4.75,
                category = "Coffee",
                imageUrl = "",
                inStock = true,
                modifiers = listOf(
                    Modifier("milk", "Milk Type", ModifierType.MILK, listOf("Whole", "Skim", "Almond", "Oat", "Soy"), 0.0),
                    Modifier("sugar", "Sugar Level", ModifierType.SUGAR, listOf("None", "Low", "Medium", "High"), 0.0)
                ),
                availableSizes = listOf("Small", "Medium", "Large"),
                tags = listOf("hot", "caffeinated", "milky")
            ),
            MenuItem(
                id = UUID.randomUUID().toString(),
                name = "Iced Coffee",
                description = "Refreshing cold brew coffee",
                price = 4.25,
                category = "Cold Drinks",
                imageUrl = "",
                inStock = true,
                modifiers = listOf(
                    Modifier("milk", "Milk Type", ModifierType.MILK, listOf("Whole", "Skim", "Almond", "Oat", "Soy"), 0.0),
                    Modifier("sugar", "Sugar Level", ModifierType.SUGAR, listOf("None", "Low", "Medium", "High"), 0.0)
                ),
                availableSizes = listOf("Small", "Medium", "Large"),
                tags = listOf("cold", "caffeinated", "refreshing")
            ),
            MenuItem(
                id = UUID.randomUUID().toString(),
                name = "Green Tea",
                description = "Organic green tea leaves",
                price = 3.00,
                category = "Tea",
                imageUrl = "",
                inStock = true,
                modifiers = listOf(
                    Modifier("sugar", "Sugar Level", ModifierType.SUGAR, listOf("None", "Low", "Medium", "High"), 0.0),
                    Modifier("temperature", "Temperature", ModifierType.TEMPERATURE, listOf("Hot", "Cold", "Iced"), 0.0)
                ),
                availableSizes = listOf("Small", "Medium", "Large"),
                tags = listOf("hot", "healthy", "antioxidant")
            ),
            MenuItem(
                id = UUID.randomUUID().toString(),
                name = "Chai Latte",
                description = "Spiced tea with steamed milk",
                price = 4.00,
                category = "Tea",
                imageUrl = "",
                inStock = true,
                modifiers = listOf(
                    Modifier("milk", "Milk Type", ModifierType.MILK, listOf("Whole", "Skim", "Almond", "Oat", "Soy"), 0.0),
                    Modifier("sugar", "Sugar Level", ModifierType.SUGAR, listOf("None", "Low", "Medium", "High"), 0.0)
                ),
                availableSizes = listOf("Small", "Medium", "Large"),
                tags = listOf("hot", "spiced", "aromatic")
            ),
            MenuItem(
                id = UUID.randomUUID().toString(),
                name = "Croissant",
                description = "Buttery French pastry",
                price = 3.50,
                category = "Pastry",
                imageUrl = "",
                inStock = true,
                modifiers = emptyList(),
                availableSizes = listOf("Regular"),
                tags = listOf("pastry", "buttery", "fresh")
            ),
            MenuItem(
                id = UUID.randomUUID().toString(),
                name = "Chocolate Chip Muffin",
                description = "Fresh baked with chocolate chips",
                price = 3.25,
                category = "Pastry",
                imageUrl = "",
                inStock = true,
                modifiers = emptyList(),
                availableSizes = listOf("Regular"),
                tags = listOf("pastry", "sweet", "chocolate")
            )
        )
    }
}
