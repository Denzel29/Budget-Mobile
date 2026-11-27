package com.denzelchiu.expense_tracker.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Commute
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalDining
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.Work
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Category icons by the key stored in the database. Keys must never be renamed, because they are
 * saved with the categories; add new ones instead.
 */
object CategoryIcons {
    private val all: Map<String, ImageVector> = linkedMapOf(
        "food" to Icons.Outlined.Restaurant,
        "groceries" to Icons.Outlined.ShoppingCart,
        "restaurant" to Icons.Outlined.LocalDining,
        "coffee" to Icons.Outlined.Coffee,
        "transport" to Icons.Outlined.DirectionsBus,
        "moto" to Icons.Outlined.TwoWheeler,
        "bus" to Icons.Outlined.Commute,
        "car" to Icons.Outlined.DirectionsCar,
        "fuel" to Icons.Outlined.LocalGasStation,
        "airtime" to Icons.Outlined.PhoneAndroid,
        "rent" to Icons.Outlined.Home,
        "shopping" to Icons.Outlined.ShoppingBag,
        "clothes" to Icons.Outlined.Checkroom,
        "household" to Icons.Outlined.Weekend,
        "utilities" to Icons.Outlined.Bolt,
        "electricity" to Icons.Outlined.ElectricBolt,
        "water" to Icons.Outlined.WaterDrop,
        "internet" to Icons.Outlined.Wifi,
        "health" to Icons.Outlined.MedicalServices,
        "fitness" to Icons.Outlined.FitnessCenter,
        "hobbies" to Icons.Outlined.Palette,
        "entertainment" to Icons.Outlined.Movie,
        "education" to Icons.Outlined.School,
        "kids" to Icons.Outlined.ChildCare,
        "pets" to Icons.Outlined.Pets,
        "travel" to Icons.Outlined.Flight,
        "savings" to Icons.Outlined.Savings,
        "fees" to Icons.Outlined.Receipt,
        "salary" to Icons.Outlined.Work,
        "business" to Icons.Outlined.BusinessCenter,
        "gift" to Icons.Outlined.CardGiftcard,
        "refund" to Icons.Outlined.Replay,
        "other_income" to Icons.Outlined.Paid,
        "wallet" to Icons.Outlined.AccountBalanceWallet,
        "other" to Icons.Outlined.MoreHoriz,
    )

    /** Keys offered in the icon picker, in display order. */
    val keys: List<String> = all.keys.toList()

    const val DEFAULT_KEY = "other"

    fun get(key: String): ImageVector = all[key] ?: Icons.Outlined.Category
}
