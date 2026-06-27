package com.thivyanstudios.liturgica.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.thivyanstudios.liturgica.data.model.LiturgicalEvent
import com.thivyanstudios.liturgica.ui.motion.MotionEngine.liturgicalStripeAnchor
import com.thivyanstudios.liturgica.ui.theme.LiturgicalTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import kotlin.math.cos
import kotlin.math.sin

private val DateFormatter = DateTimeFormatter.ofPattern("EEE, MMM")

/**
 * A custom Rosary icon that looks more representative than standard icons.
 */
@Composable
fun RosaryIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Canvas(modifier = modifier.size(24.dp)) {
        val center = Offset(size.width / 2, size.height * 0.4f)
        val radius = size.width * 0.35f
        
        // Loop beads
        for (i in 0 until 10) {
            val angle = i * (2 * Math.PI / 10) - Math.PI / 2
            drawCircle(
                color = tint,
                radius = 1.2.dp.toPx(),
                center = Offset(
                    center.x + radius * cos(angle).toFloat(),
                    center.y + radius * sin(angle).toFloat()
                )
            )
        }
        
        // Tail
        val tailStart = Offset(center.x, center.y + radius)
        val crossTop = tailStart.y + 4.dp.toPx()
        
        // Medal
        drawCircle(color = tint, radius = 1.5.dp.toPx(), center = Offset(center.x, tailStart.y + 1.dp.toPx()))
        
        // Cross
        val crossWidth = 6.dp.toPx()
        val crossHeight = 9.dp.toPx()
        val crossCenterX = center.x
        val crossCenterY = crossTop + crossHeight * 0.35f
        
        // Vertical
        drawLine(
            color = tint,
            start = Offset(crossCenterX, crossTop),
            end = Offset(crossCenterX, crossTop + crossHeight),
            strokeWidth = 1.2.dp.toPx()
        )
        // Horizontal
        drawLine(
            color = tint,
            start = Offset(crossCenterX - crossWidth / 2, crossCenterY),
            end = Offset(crossCenterX + crossWidth / 2, crossCenterY),
            strokeWidth = 1.2.dp.toPx()
        )
    }
}

/**
 * Standard large header used across secondary screens (Starred, Details).
 */
@Composable
fun LiturgicaHeader(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        IconButton(
            onClick = onBackClick,
            colors = IconButtonDefaults.iconButtonColors(contentColor = contentColor)
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.size(32.dp)
            )
        }
        Text(
            text = title.lowercase(),
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 72.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-4).sp
            ),
            color = contentColor.copy(alpha = 0.9f),
            modifier = Modifier.weight(1f, fill = false)
        )
        if (trailingIcon != null) {
            Box(modifier = Modifier.padding(start = 8.dp)) {
                trailingIcon()
            }
        }
    }
}

/**
 * A reusable list of liturgical events, typically used in search results or starred events.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun EventList(
    events: LazyPagingItems<LiturgicalEvent>,
    onEventClick: (String) -> Unit,
    onStarClick: (LiturgicalEvent) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp)
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (events.itemCount == 0) {
            item {
                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No events found", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        items(
            count = events.itemCount,
            key = events.itemKey { it.uid },
            contentType = { "event" }
        ) { index ->
            val event = events[index]
            if (event != null) {
                CarouselCard(
                    event = event,
                    onClick = { onEventClick(event.uid) },
                    onStarClick = { onStarClick(event) },
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                EventPlaceholder(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/**
 * Standard card used in horizontal carousels or lists to represent a liturgical event.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun CarouselCard(
    event: LiturgicalEvent,
    onClick: () -> Unit,
    onStarClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier
) {
    val date = remember(event.startDateTimestamp) {
        val instant = Instant.ofEpochMilli(event.startDateTimestamp)
        instant.atZone(ZoneId.systemDefault()).toLocalDate()
    }

    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = modifier
            .width(260.dp)
            .height(180.dp)
    ) {
        val colorType = event.getLiturgicalColor()
        val liturgicalColor = LiturgicalTheme.getColor(colorType)
        
        Box(modifier = Modifier.fillMaxSize()) {
            // Background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            // Liturgical Season Stripe - Vertical on the right
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(8.dp)
                    .align(Alignment.CenterEnd)
                    .background(liturgicalColor)
                    .liturgicalStripeAnchor(
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        key = event.uid
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val cardContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    Column {
                        Text(
                            text = date.dayOfMonth.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = cardContentColor
                        )
                        Text(
                            text = date.format(DateFormatter),
                            style = MaterialTheme.typography.labelMedium,
                            color = cardContentColor.copy(alpha = 0.6f)
                        )
                    }
                    IconButton(
                        onClick = onStarClick,
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = cardContentColor
                        )
                    ) {
                        Icon(
                            imageVector = if (event.isStarred) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Star",
                            tint = if (event.isStarred) MaterialTheme.colorScheme.primary else cardContentColor.copy(alpha = 0.6f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = event.summary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (event.isHolyDayOfObligation() || event.getFastingRequirement() != null) {
                        Box(
                            modifier = Modifier
                                    .size(8.dp)
                                    .background(MaterialTheme.colorScheme.error, RoundedCornerShape(4.dp))
                        )
                    }
                    if (event.massLink != null || event.readingsLink != null) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = "Readings Available",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * A placeholder for event cards during loading or as a placeholder in a list.
 */
@Composable
fun EventPlaceholder(modifier: Modifier = Modifier) {
    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        modifier = modifier.height(180.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp).align(Alignment.Center),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            )
        }
    }
}
