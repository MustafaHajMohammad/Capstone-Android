package com.mustafa.mycoffeeshopapp.data.model

import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class User(
    val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val favoriteDrinks: List<String> = emptyList(),
    val preferredMilk: String? = null,
    val preferredSugar: String? = null
) : Parcelable
