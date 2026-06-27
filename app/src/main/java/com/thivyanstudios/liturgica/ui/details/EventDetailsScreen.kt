package com.thivyanstudios.liturgica.ui.details

import android.content.res.Configuration
import android.text.method.LinkMovementMethod
import android.util.TypedValue
import android.widget.TextView
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat
import androidx.compose.ui.res.stringResource
import com.thivyanstudios.liturgica.R
import com.thivyanstudios.liturgica.data.model.LiturgicalEvent
import com.thivyanstudios.liturgica.data.model.MissaletteData
import com.thivyanstudios.liturgica.ui.components.LiturgicaHeader
import com.thivyanstudios.liturgica.ui.dashboard.DashboardViewModel
import com.thivyanstudios.liturgica.ui.motion.MotionEngine.liturgicalStripeAnchor
import com.thivyanstudios.liturgica.ui.theme.LiturgicalTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Screen displaying detailed information about a specific [LiturgicalEvent].
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun EventDetailsScreen(
    eventId: String,
    viewModel: DashboardViewModel,
    onBack: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    var event by remember { mutableStateOf<LiturgicalEvent?>(null) }
    var missalette by remember { mutableStateOf<MissaletteData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isLoadingMissalette by remember { mutableStateOf(false) }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    LaunchedEffect(eventId) {
        event = viewModel.getEventById(eventId)
        isLoading = false
        
        event?.massLink?.let { url ->
            isLoadingMissalette = true
            missalette = viewModel.getMissalette(url)
            isLoadingMissalette = false
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (event == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.event_not_found), color = MaterialTheme.colorScheme.onBackground)
            }
        } else {
            val eventNonNull = event!!
            val colorType = eventNonNull.getLiturgicalColor()
            val liturgicalColor = LiturgicalTheme.getColor(colorType)

            val startDateTime = remember(eventNonNull.startDateTimestamp) {
                Instant.ofEpochMilli(eventNonNull.startDateTimestamp).atZone(ZoneId.systemDefault())
            }
            val dateOnlyFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy") }

            val displayStart = remember(eventNonNull.startDateTimestamp) {
                startDateTime.format(dateOnlyFormatter)
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Liturgical Season Stripe - Vertical on the right
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(16.dp)
                        .align(Alignment.CenterEnd)
                        .background(liturgicalColor)
                        .liturgicalStripeAnchor(
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                            key = eventNonNull.uid
                        )
                )

                if (isLandscape) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Left Panel: Header and Basic Info
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            LiturgicaHeader(
                                title = stringResource(R.string.title_details),
                                onBackClick = onBack,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(0.dp)
                            )

                            if (eventNonNull.isHolyDayOfObligation()) {
                                Surface(color = MaterialTheme.colorScheme.error, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = stringResource(R.string.label_holy_day),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onError
                                    )
                                }
                            }

                            Text(text = eventNonNull.summary, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = liturgicalColor)

                            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                                DetailRow(icon = Icons.Rounded.CalendarToday, label = stringResource(R.string.label_when), value = displayStart, accentColor = liturgicalColor)
                                if (!eventNonNull.category.isNullOrEmpty()) {
                                    DetailRow(icon = Icons.Rounded.Category, label = stringResource(R.string.label_category), value = eventNonNull.category, accentColor = liturgicalColor)
                                }
                                val fast = eventNonNull.getFastingRequirement()
                                if (fast != null) {
                                    DetailRow(icon = Icons.Rounded.RestaurantMenu, label = stringResource(R.string.label_discipline), value = fast.uppercase(), accentColor = liturgicalColor)
                                }
                            }
                        }

                        // Right Panel: Content (Description & Missalette)
                        Column(
                            modifier = Modifier
                                .weight(1.2f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(top = 48.dp, start = 24.dp, end = 48.dp) // Extra padding for stripe
                        ) {
                            if (missalette != null) {
                                MissaletteSection(missalette!!, liturgicalColor)
                                Spacer(modifier = Modifier.height(32.dp))
                            } else if (isLoadingMissalette) {
                                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = liturgicalColor)
                                }
                                Spacer(modifier = Modifier.height(32.dp))
                            }

                            if (!eventNonNull.description.isNullOrEmpty()) {
                                Text(
                                    text = stringResource(R.string.label_description),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                val textColor = MaterialTheme.colorScheme.onSurface.toArgb()
                                val linkColor = liturgicalColor.toArgb()
                                AndroidView(
                                    factory = { context ->
                                        TextView(context).apply {
                                            setTextColor(textColor)
                                            setLinkTextColor(linkColor)
                                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                                            setLineSpacing(0f, 1.4f)
                                            movementMethod = LinkMovementMethod.getInstance()
                                        }
                                    },
                                    update = { textView ->
                                        textView.text = HtmlCompat.fromHtml(eventNonNull.description ?: "", HtmlCompat.FROM_HTML_MODE_LEGACY)
                                    }
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        LiturgicaHeader(
                            title = stringResource(R.string.title_details),
                            onBackClick = onBack,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )

                        Column(
                            modifier = Modifier.padding(start = 24.dp, end = 40.dp), // Extra padding on right for stripe
                            verticalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            if (eventNonNull.isHolyDayOfObligation()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.error,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.NotificationImportant,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onError,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.label_holy_day_obligation),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.onError
                                        )
                                    }
                                }
                            }

                            Text(
                                text = eventNonNull.summary,
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = liturgicalColor // Use liturgical color for the main title
                            )

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(20.dp)
                                ) {
                                    DetailRow(
                                        icon = Icons.Rounded.CalendarToday,
                                        label = stringResource(R.string.label_when),
                                        value = displayStart,
                                        accentColor = liturgicalColor
                                    )

                                    if (!eventNonNull.category.isNullOrEmpty()) {
                                        DetailRow(
                                            icon = Icons.Rounded.Category,
                                            label = stringResource(R.string.label_category),
                                            value = eventNonNull.category,
                                            accentColor = liturgicalColor
                                        )
                                    }

                                    if (!eventNonNull.location.isNullOrEmpty()) {
                                        DetailRow(
                                            icon = Icons.Rounded.LocationOn,
                                            label = stringResource(R.string.label_location),
                                            value = eventNonNull.location,
                                            accentColor = liturgicalColor
                                        )
                                    }
                                    
                                    val fast = eventNonNull.getFastingRequirement()
                                    if (fast != null) {
                                        DetailRow(
                                            icon = Icons.Rounded.RestaurantMenu,
                                            label = stringResource(R.string.label_discipline),
                                            value = fast.uppercase(),
                                            accentColor = liturgicalColor
                                        )
                                    }
                                }
                            }

                            if (missalette != null) {
                                MissaletteSection(missalette!!, liturgicalColor)
                            } else if (isLoadingMissalette) {
                                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = liturgicalColor)
                                }
                            }

                            if (!eventNonNull.description.isNullOrEmpty()) {
                                Column(
                                    modifier = Modifier.padding(bottom = 48.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.label_description),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                    
                                    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()
                                    val linkColor = liturgicalColor.toArgb()

                                    AndroidView(
                                        factory = { context ->
                                            TextView(context).apply {
                                                setTextColor(textColor)
                                                setLinkTextColor(linkColor)
                                                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                                                setLineSpacing(0f, 1.4f)
                                                movementMethod = LinkMovementMethod.getInstance()
                                            }
                                        },
                                        update = { textView ->
                                            textView.text = HtmlCompat.fromHtml(
                                                eventNonNull.description ?: "",
                                                HtmlCompat.FROM_HTML_MODE_LEGACY
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Displays reading data for a liturgical event.
 */
@Composable
fun MissaletteSection(missalette: MissaletteData, accentColor: Color) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.label_missalette),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )

        if (!missalette.collect.isNullOrEmpty()) {
            ReadingCard(title = stringResource(R.string.label_collect), reference = "", text = missalette.collect, accentColor = accentColor)
        }
        
        missalette.firstReading?.let { ReadingCard(it.title, it.reference, it.text, accentColor) }
        missalette.psalm?.let { ReadingCard(it.title, it.reference, it.text, accentColor) }
        missalette.secondReading?.let { ReadingCard(it.title, it.reference, it.text, accentColor) }
        missalette.gospel?.let { ReadingCard(it.title, it.reference, it.text, accentColor) }
        
        Text(
            text = stringResource(R.string.label_source, missalette.sourceUrl ?: ""),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}

/**
 * A card representing a single liturgical reading or prayer.
 */
@Composable
fun ReadingCard(title: String, reference: String, text: String, accentColor: Color) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = accentColor
                )
                Text(
                    text = reference,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 28.sp,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
            )
        }
    }
}

/**
 * A simple row for displaying a labeled metadata field with an icon.
 */
@Composable
fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accentColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            color = accentColor.copy(alpha = 0.1f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
