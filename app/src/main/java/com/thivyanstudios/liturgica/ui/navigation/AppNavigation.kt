package com.thivyanstudios.liturgica.ui.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.thivyanstudios.liturgica.ui.dashboard.DashboardScreen
import com.thivyanstudios.liturgica.ui.dashboard.DashboardViewModel
import com.thivyanstudios.liturgica.ui.details.EventDetailsScreen
import com.thivyanstudios.liturgica.ui.rosary.RosaryScreen
import com.thivyanstudios.liturgica.ui.settings.SettingsScreen
import com.thivyanstudios.liturgica.ui.starred.StarredEventsScreen
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

/**
 * Provides the mapping between [NavKey] and [NavEntry] for the application.
 * Centralizes the navigation graph definition.
 */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3AdaptiveApi::class)
object AppNavigation {

    fun provideNavEntry(
        key: NavKey,
        backStack: NavBackStack<NavKey>,
        dashboardViewModel: DashboardViewModel,
        sharedTransitionScope: SharedTransitionScope
    ): NavEntry<NavKey> {
        return when (key) {
            is Destination.Dashboard -> {
                NavEntry(
                    key = key,
                    metadata = ListDetailSceneStrategy.listPane(
                        detailPlaceholder = { DashboardDetailPlaceholder() }
                    )
                ) {
                    val animatedVisibilityScope = LocalNavAnimatedContentScope.current
                    DashboardScreen(
                        viewModel = dashboardViewModel,
                        onNavigateToDetails = { eventId ->
                            backStack.navigateToDetails(eventId)
                        },
                        onNavigateToStarred = {
                            backStack.add(Destination.Starred)
                        },
                        onNavigateToRosary = {
                            backStack.add(Destination.Rosary)
                        },
                        onNavigateToSettings = {
                            backStack.add(Destination.Settings)
                        },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                }
            }
            is Destination.Starred -> {
                NavEntry(
                    key = key,
                    metadata = ListDetailSceneStrategy.listPane()
                ) {
                    val animatedVisibilityScope = LocalNavAnimatedContentScope.current
                    StarredEventsScreen(
                        viewModel = dashboardViewModel,
                        onNavigateToDetails = { eventId ->
                            backStack.navigateToDetails(eventId)
                        },
                        onBack = { backStack.pop() },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                }
            }
            is Destination.EventDetails -> {
                NavEntry(
                    key = key,
                    metadata = ListDetailSceneStrategy.detailPane()
                ) {
                    val animatedVisibilityScope = LocalNavAnimatedContentScope.current
                    EventDetailsScreen(
                        eventId = key.eventId,
                        viewModel = dashboardViewModel,
                        onBack = { backStack.pop() },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                }
            }
            is Destination.Rosary -> {
                NavEntry(
                    key = key,
                    metadata = ListDetailSceneStrategy.listPane()
                ) {
                    RosaryScreen(onBack = { backStack.pop() })
                }
            }
            is Destination.Settings -> {
                NavEntry(
                    key = key,
                    metadata = ListDetailSceneStrategy.listPane()
                ) {
                    val icsUrl by dashboardViewModel.icsUrl.collectAsState()
                    SettingsScreen(
                        currentUrl = icsUrl ?: "",
                        onBack = { backStack.pop() },
                        onSaveUrl = { dashboardViewModel.saveAndRefreshUrl(it) }
                    )
                }
            }
            else -> error("Unknown key: $key")
        }
    }

    private fun NavBackStack<NavKey>.navigateToDetails(eventId: String) {
        // Remove existing details to avoid deep stacking in adaptive layouts
        this.removeIf { it is Destination.EventDetails }
        this.add(Destination.EventDetails(eventId))
    }

    private fun NavBackStack<NavKey>.pop() {
        if (this.size > 1) this.removeAt(this.lastIndex)
    }

    @Composable
    private fun DashboardDetailPlaceholder() {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Select a liturgical event to view details",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
