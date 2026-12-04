package com.harun.splitledger.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object TripsRoute : NavKey

@Serializable
data class TripDetailRoute(val tripId: String) : NavKey

@Serializable
data class ExpenseEditorRoute(
    val tripId: String,
    val expenseId: String? = null,
) : NavKey

@Serializable
data class TripEditorRoute(val tripId: String? = null) : NavKey

@Serializable
data object SettingsRoute : NavKey