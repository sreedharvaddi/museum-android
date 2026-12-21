package com.sree.museum.collection.ui.nav

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Navigation 3 sealed-class destinations with typed argument classes.
 * Replaces the old string-route / URLEncoded-query-param pattern.
 *
 * Each destination implements [NavKey] and is [Serializable] so the Navigation 3
 * back stack can be saved and restored across configuration changes and process death.
 */
@Serializable
sealed class MuseumDestinations : NavKey {

    /** Home list – no arguments. */
    @Serializable
    data object List : MuseumDestinations()

    /** Search screen – no arguments. */
    @Serializable
    data object Search : MuseumDestinations()

    /** Detail screen. */
    @Serializable
    data class Detail(val path: String) : MuseumDestinations()
}
