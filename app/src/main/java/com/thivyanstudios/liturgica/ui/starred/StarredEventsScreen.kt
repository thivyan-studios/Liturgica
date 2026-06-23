package com.thivyanstudios.liturgica.ui.starred

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.compose.ui.res.stringResource
import com.thivyanstudios.liturgica.R
import com.thivyanstudios.liturgica.ui.components.EventList
import com.thivyanstudios.liturgica.ui.components.LiturgicaHeader
import com.thivyanstudios.liturgica.ui.dashboard.DashboardViewModel

/**
 * Screen displaying the list of events starred by the user.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun StarredEventsScreen(
    viewModel: DashboardViewModel,
    onNavigateToDetails: (String) -> Unit,
    onBack: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val starredEvents = viewModel.starredEvents.collectAsLazyPagingItems()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            LiturgicaHeader(
                title = stringResource(R.string.title_starred),
                onBackClick = onBack
            )

            Box(modifier = Modifier.weight(1f)) {
                if (starredEvents.itemCount == 0) {
                    EmptyStarredState()
                } else {
                    EventList(
                        events = starredEvents,
                        onEventClick = onNavigateToDetails,
                        onStarClick = { viewModel.toggleStar(it) },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Shown when there are no starred events.
 */
@Composable
fun EmptyStarredState() {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Rounded.Star,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.empty_starred_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.empty_starred_message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}
