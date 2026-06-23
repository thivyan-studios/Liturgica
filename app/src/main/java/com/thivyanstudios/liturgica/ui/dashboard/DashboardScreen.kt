package com.thivyanstudios.liturgica.ui.dashboard

import android.content.res.Configuration
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import androidx.compose.ui.res.stringResource
import com.thivyanstudios.liturgica.R
import com.thivyanstudios.liturgica.data.model.LiturgicalEvent
import com.thivyanstudios.liturgica.ui.components.RosaryIcon
import com.thivyanstudios.liturgica.ui.components.CarouselCard
import com.thivyanstudios.liturgica.ui.components.EventList
import com.thivyanstudios.liturgica.ui.motion.MotionEngine.liturgicalStripeAnchor
import com.thivyanstudios.liturgica.ui.theme.LiturgicalTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * The main dashboard screen of the application.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToDetails: (String) -> Unit,
    onNavigateToStarred: () -> Unit,
    onNavigateToRosary: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val events = viewModel.dailyEvents.collectAsLazyPagingItems()
    val searchResults = viewModel.searchResults.collectAsLazyPagingItems()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val icsUrl by viewModel.icsUrl.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    var showUrlDialog by remember { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->
        if (isLandscape) {
            Row(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                // Left Panel: Header and Search
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1.2f)
                        .padding(start = 24.dp, top = 24.dp, end = 24.dp)
                ) {
                    Text(
                        text = if (searchQuery.isEmpty()) {
                            stringResource(R.string.title_dashboard)
                        } else {
                            stringResource(R.string.title_search)
                        },
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 60.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-3).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                        modifier = Modifier.offset(x = (-4).dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = { viewModel.updateSearchQuery(it) }
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (searchQuery.isEmpty()) {
                        Row(
                            modifier = Modifier.padding(bottom = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(onClick = onNavigateToRosary) {
                                RosaryIcon(tint = MaterialTheme.colorScheme.onSurface)
                            }
                            IconButton(onClick = onNavigateToStarred) {
                                Icon(Icons.Rounded.Star, contentDescription = stringResource(R.string.title_starred))
                            }
                            IconButton(onClick = { showUrlDialog = true }) {
                                Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                            }
                        }
                    } else {
                        TextButton(
                            onClick = { viewModel.updateSearchQuery("") },
                            modifier = Modifier.padding(bottom = 24.dp)
                        ) {
                            Text(stringResource(R.string.action_cancel), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Right Panel: Content
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(2f)
                ) {
                    if (searchQuery.isNotEmpty()) {
                        EventList(
                            events = searchResults,
                            onEventClick = onNavigateToDetails,
                            onStarClick = { viewModel.toggleStar(it) },
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
                        )
                    } else if (events.itemCount == 0 && uiState is DashboardUiState.Idle) {
                        EmptyState(onConfigureClick = { showUrlDialog = true })
                    } else {
                        DashboardContent(
                            events = events,
                            onEventClick = onNavigateToDetails,
                            onStarClick = { viewModel.toggleStar(it) },
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                    }

                    if (uiState is DashboardUiState.Loading) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = Color.Transparent
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (searchQuery.isEmpty()) {
                            stringResource(R.string.title_dashboard)
                        } else {
                            stringResource(R.string.title_search)
                        },
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-4).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                        modifier = Modifier.offset(x = (-4).dp)
                    )
                    
                    if (searchQuery.isEmpty()) {
                        Row {
                            IconButton(onClick = onNavigateToRosary) {
                                RosaryIcon(tint = MaterialTheme.colorScheme.onSurface)
                            }
                            IconButton(onClick = onNavigateToStarred) {
                                Icon(Icons.Rounded.Star, contentDescription = stringResource(R.string.title_starred))
                            }
                            IconButton(onClick = { showUrlDialog = true }) {
                                Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                            }
                        }
                    } else {
                        TextButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Text(stringResource(R.string.action_cancel), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                SearchBar(
                    query = searchQuery,
                    onQueryChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier
                        .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
                )

                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isNotEmpty()) {
                        EventList(
                            events = searchResults,
                            onEventClick = onNavigateToDetails,
                            onStarClick = { viewModel.toggleStar(it) },
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
                        )
                    } else if (events.itemCount == 0 && uiState is DashboardUiState.Idle) {
                        EmptyState(onConfigureClick = { showUrlDialog = true })
                    } else {
                        DashboardContent(
                            events = events,
                            onEventClick = onNavigateToDetails,
                            onStarClick = { viewModel.toggleStar(it) },
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                    }

                    if (uiState is DashboardUiState.Loading) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = Color.Transparent
                        )
                    }
                }
            }
        }
    }

    if (showUrlDialog) {
        IcsUrlDialog(
            currentUrl = icsUrl ?: "",
            onDismiss = { showUrlDialog = false },
            onSave = {
                viewModel.saveAndRefreshUrl(it)
                showUrlDialog = false
            }
        )
    }
}

/**
 * Shown when no calendar URL is configured.
 */
@Composable
fun EmptyState(onConfigureClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            shape = RoundedCornerShape(32.dp),
            modifier = Modifier.size(160.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = stringResource(R.string.welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.welcome_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onConfigureClick,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.height(64.dp).fillMaxWidth(0.7f)
        ) {
            Icon(Icons.Rounded.Link, contentDescription = null)
            Spacer(modifier = Modifier.width(12.dp))
            Text(stringResource(R.string.action_add_ics), style = MaterialTheme.typography.titleMedium)
        }
    }
}

/**
 * Main content of the dashboard including the Hero section and Horizontal Carousel.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun DashboardContent(
    events: LazyPagingItems<LiturgicalEvent>,
    onEventClick: (String) -> Unit,
    onStarClick: (LiturgicalEvent) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Hero Section - The very next event
        if (events.itemCount > 0) {
            val heroEvent = events[0]
            if (heroEvent != null) {
                Text(
                    text = stringResource(R.string.label_next_event),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
                )
                HeroCard(
                    event = heroEvent,
                    onClick = { onEventClick(heroEvent.uid) },
                    onStarClick = { onStarClick(heroEvent) },
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // 2. The Path Ahead - Horizontal Carousel
        Text(
            text = stringResource(R.string.label_path_ahead),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
        )
        
        val rowState = androidx.compose.foundation.lazy.rememberLazyListState()
        LazyRow(
            state = rowState,
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            flingBehavior = rememberSnapFlingBehavior(lazyListState = rowState),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(
                count = (events.itemCount - 1).coerceAtLeast(0),
                key = { index -> events.itemKey { it.uid }.invoke(index + 1) },
                contentType = { "event" }
            ) { index ->
                val event = events[index + 1]
                if (event != null) {
                    CarouselCard(
                        event = event,
                        onClick = { onEventClick(event.uid) },
                        onStarClick = { onStarClick(event) },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                }
            }
        }
    }
}

/**
 * Large featured card for the current or next liturgical event.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun HeroCard(
    event: LiturgicalEvent,
    onClick: () -> Unit,
    onStarClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val date = remember(event.startDateTimestamp) {
        val instant = Instant.ofEpochMilli(event.startDateTimestamp)
        instant.atZone(ZoneId.systemDefault()).toLocalDate()
    }
    
    val isToday = remember(date) {
        date == LocalDate.now()
    }

    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .height(320.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background Gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF1A1C1E),
                                Color(0xFF2D2F31)
                            )
                        )
                    )
            )

            // Liturgical Season Stripe - Vertical on the right
            val colorType = event.getLiturgicalColor()
            val liturgicalColor = LiturgicalTheme.getColor(colorType)

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(12.dp)
                    .align(Alignment.CenterEnd)
                    .background(liturgicalColor)
                    .liturgicalStripeAnchor(
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        key = event.uid
                    )
            )

            // Subtle Glowing Gradient from the stripe
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(100.dp)
                    .align(Alignment.CenterEnd)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, liturgicalColor.copy(alpha = 0.15f))
                        )
                    )
            )

            val headerContentColor = Color.White

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = headerContentColor
                        )
                        Text(
                            text = date.month.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Medium,
                            color = headerContentColor.copy(alpha = 0.8f)
                        )
                    }

                    if (!isToday) {
                        IconButton(
                            onClick = onStarClick,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = headerContentColor.copy(alpha = 0.2f)
                            )
                        ) {
                            Icon(
                                imageVector = if (event.isStarred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "Star",
                                tint = headerContentColor
                            )
                        }
                    }
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!event.category.isNullOrEmpty()) {
                            Surface(
                                color = headerContentColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = event.category,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = headerContentColor
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        if (event.isHolyDayOfObligation()) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.NotificationImportant,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.label_holy_day),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        val fast = event.getFastingRequirement()
                        if (fast != null) {
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = fast.uppercase(),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = headerContentColor
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = event.summary,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = headerContentColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Custom search bar component.
 */
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(32.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Icon(
                Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_hint),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                androidx.compose.foundation.text.BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier.fillMaxWidth(),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            keyboardController?.hide()
                        }
                    )
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = Color.White)
                }
            }
            Icon(
                Icons.Rounded.Mic,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

/**
 * Dialog for configuring the ICS URL.
 */
@Composable
fun IcsUrlDialog(currentUrl: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var url by remember { mutableStateOf(currentUrl) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_ics_title)) },
        text = {
            Column {
                Text(stringResource(R.string.dialog_ics_message))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(stringResource(R.string.dialog_ics_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_ics_placeholder)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
        },
        confirmButton = { Button(onClick = { onSave(url) }) { Text(stringResource(R.string.action_save_sync)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}
