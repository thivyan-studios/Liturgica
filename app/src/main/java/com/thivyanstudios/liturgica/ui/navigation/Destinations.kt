package com.thivyanstudios.liturgica.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Navigation destinations for the application.
 */
@Serializable
sealed interface Destination : NavKey {
    @Serializable
    data object Dashboard : Destination

    @Serializable
    data class EventDetails(val eventId: String) : Destination

    @Serializable
    data object Starred : Destination

    @Serializable
    data object Rosary : Destination

    @Serializable
    data object Settings : Destination
}
