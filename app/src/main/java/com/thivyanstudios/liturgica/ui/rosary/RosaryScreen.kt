package com.thivyanstudios.liturgica.ui.rosary

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.thivyanstudios.liturgica.R
import com.thivyanstudios.liturgica.ui.components.LiturgicaHeader
import kotlin.math.cos
import kotlin.math.sin

enum class BeadType { CRUCIFIX, OUR_FATHER, HAIL_MARY, MEDAL }

data class Bead(
    val type: BeadType,
    val label: String,
    val prayer: String,
    val mystery: String? = null
)

/**
 * A virtual rosary screen that provides a top-down view of a rosary.
 * It features tactile haptic feedback and a clean, focused aesthetic.
 */
@Composable
fun RosaryScreen(onBack: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var currentBeadIndex by remember { mutableIntStateOf(0) }
    
    val beads = remember(context) { createRosaryBeads(context) }
    val currentBead = beads[currentBeadIndex % beads.size]

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            LiturgicaHeader(
                title = stringResource(R.string.title_rosary),
                onBackClick = onBack,
                contentColor = MaterialTheme.colorScheme.primary
            )
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                RosaryView(
                    beads = beads,
                    currentIndex = currentBeadIndex,
                    onBeadClick = { index ->
                        currentBeadIndex = index
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                )
            }

            // Prayer Info Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
                shape = RoundedCornerShape(32.dp, 32.dp, 0.dp, 0.dp),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = currentBead.label.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = currentBead.prayer,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 18.sp,
                                lineHeight = 26.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontWeight = FontWeight.Light,
                            maxLines = 3,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { if (currentBeadIndex > 0) currentBeadIndex-- },
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.action_previous),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                fontSize = 14.sp
                            )
                        }
                        
                        Text(
                            text = "${(currentBeadIndex % beads.size) + 1} / ${beads.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )

                        Button(
                            onClick = { currentBeadIndex++ },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.action_next),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RosaryView(
    beads: List<Bead>,
    currentIndex: Int,
    onBeadClick: (Int) -> Unit
) {
    val density = LocalDensity.current
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        
        // Center the main loop
        val center = Offset(widthPx / 2f, heightPx / 4.0f)
        val radiusX = widthPx * 0.44f
        val radiusY = heightPx * 0.26f
        
        // Background loop string with a "soft" glow effect
        val stringColor = MaterialTheme.colorScheme.onBackground
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Inner core string
            drawOval(
                color = stringColor.copy(alpha = 0.2f),
                topLeft = Offset(center.x - radiusX, center.y - radiusY),
                size = androidx.compose.ui.geometry.Size(radiusX * 2, radiusY * 2),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
            )
            // Outer glow for string
            drawOval(
                color = stringColor.copy(alpha = 0.05f),
                topLeft = Offset(center.x - radiusX, center.y - radiusY),
                size = androidx.compose.ui.geometry.Size(radiusX * 2, radiusY * 2),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
            )
            
            // Draw tail string
            val tailEnd = Offset(center.x, center.y + radiusY + 180.dp.toPx())
            drawLine(
                color = stringColor.copy(alpha = 0.2f),
                start = Offset(center.x, center.y + radiusY),
                end = tailEnd,
                strokeWidth = 1.5.dp.toPx()
            )
            drawLine(
                color = stringColor.copy(alpha = 0.05f),
                start = Offset(center.x, center.y + radiusY),
                end = tailEnd,
                strokeWidth = 4.dp.toPx()
            )
        }

        beads.forEachIndexed { index, bead ->
            val pos = with(density) {
                if (index < 7) {
                    // Tail (7 beads: Crucifix, OF, 3HM, OF, Medal)
                    val tailBaseY = center.y + radiusY + 180.dp.toPx()
                    val tailY = when (index) {
                        0 -> tailBaseY // Crucifix
                        1 -> tailBaseY - 40.dp.toPx() // OF
                        2 -> tailBaseY - 75.dp.toPx() // HM 1
                        3 -> tailBaseY - 90.dp.toPx() // HM 2
                        4 -> tailBaseY - 105.dp.toPx() // HM 3
                        5 -> tailBaseY - 140.dp.toPx() // OF
                        6 -> center.y + radiusY // Medal (Join)
                        else -> 0f
                    }
                    Offset(center.x, tailY)
                } else {
                    // Main Loop (55 beads)
                    val loopIndex = index - 7
                    val set = loopIndex / 11
                    val posInSet = loopIndex % 11
                    
                    val baseAngle = Math.PI / 2.0
                    val setAngleWidth = (2.0 * Math.PI) / 5.0
                    
                    val angleOffset = if (posInSet == 0) {
                        0.0
                    } else {
                        0.22 + (posInSet - 1) * 0.085
                    }
                    
                    val finalAngle = baseAngle + (set * setAngleWidth) + angleOffset
                    
                    Offset(
                        center.x + radiusX * cos(finalAngle).toFloat(),
                        center.y + radiusY * sin(finalAngle).toFloat()
                    )
                }
            }

            BeadComponent(
                bead = bead,
                isSelected = index == currentIndex % beads.size,
                onClick = { onBeadClick(index) },
                modifier = Modifier.graphicsLayer {
                    val sizePx = when (bead.type) {
                        BeadType.CRUCIFIX -> 64.dp.toPx()
                        BeadType.MEDAL -> 28.dp.toPx()
                        BeadType.OUR_FATHER -> 22.dp.toPx()
                        else -> 14.dp.toPx()
                    }
                    translationX = pos.x - (sizePx / 2)
                    translationY = pos.y - (sizePx / 2)
                }
            )
        }
    }
}

@Composable
fun BeadComponent(
    bead: Bead,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val size = when (bead.type) {
        BeadType.CRUCIFIX -> 64.dp
        BeadType.MEDAL -> 28.dp
        BeadType.OUR_FATHER -> 22.dp
        BeadType.HAIL_MARY -> 14.dp
    }
    
    val baseColor = when (bead.type) {
        BeadType.CRUCIFIX -> Color(0xFFD4AF37) // Gold
        BeadType.MEDAL -> Color(0xFFD4AF37)    // Gold
        BeadType.OUR_FATHER -> Color(0xFF3E2723) // Deep Rosewood
        BeadType.HAIL_MARY -> Color(0xFF6D4C41)   // Walnut
    }

    val shape = if (bead.type == BeadType.CRUCIFIX) RoundedCornerShape(4.dp) else CircleShape

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (isSelected) 12.dp else 2.dp,
                shape = shape,
                ambientColor = Color.Black,
                spotColor = Color.Black
            )
            .graphicsLayer {
                if (isSelected && bead.type != BeadType.CRUCIFIX) {
                    scaleX = 1.35f
                    scaleY = 1.35f
                }
            }
            .background(
                brush = Brush.radialGradient(
                    colors = if (isSelected) {
                        listOf(Color(0xFFFFE082), baseColor, baseColor.copy(alpha = 0.9f))
                    } else {
                        listOf(baseColor.copy(alpha = 1.0f), baseColor.copy(alpha = 0.8f))
                    }
                ),
                shape = shape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (bead.type == BeadType.CRUCIFIX) {
            // Refined Latin Cross - Dark Wood inlay effect
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // Vertical bar
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(5.dp)
                        .background(Color(0xFF212121).copy(alpha = 0.7f), RoundedCornerShape(2.5.dp))
                )
                // Horizontal bar
                Box(
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .fillMaxWidth(0.65f)
                        .height(5.dp)
                        .background(Color(0xFF212121).copy(alpha = 0.7f), RoundedCornerShape(2.5.dp))
                )
            }
        } else if (bead.type == BeadType.MEDAL) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = Color(0xFF212121).copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

fun createRosaryBeads(context: android.content.Context): List<Bead> {
    val list = mutableListOf<Bead>()
    
    // Tail
    list.add(Bead(BeadType.CRUCIFIX, context.getString(R.string.bead_crucifix), context.getString(R.string.prayer_creed)))
    list.add(Bead(BeadType.OUR_FATHER, context.getString(R.string.bead_our_father), context.getString(R.string.prayer_lords_prayer)))
    list.add(Bead(BeadType.HAIL_MARY, context.getString(R.string.bead_hail_mary), context.getString(R.string.prayer_hail_mary_faith)))
    list.add(Bead(BeadType.HAIL_MARY, context.getString(R.string.bead_hail_mary), context.getString(R.string.prayer_hail_mary_hope)))
    list.add(Bead(BeadType.HAIL_MARY, context.getString(R.string.bead_hail_mary), context.getString(R.string.prayer_hail_mary_charity)))
    list.add(Bead(BeadType.OUR_FATHER, context.getString(R.string.bead_glory_be), context.getString(R.string.prayer_glory_be)))
    list.add(Bead(BeadType.MEDAL, context.getString(R.string.bead_medal), context.getString(R.string.prayer_hail_holy_queen)))
    
    // Main Loop
    for (decade in 1..5) {
        list.add(Bead(BeadType.OUR_FATHER, context.getString(R.string.decade_label, decade), context.getString(R.string.prayer_lords_prayer)))
        repeat(10) { i ->
            list.add(Bead(BeadType.HAIL_MARY, context.getString(R.string.decade_bead_label, decade, i + 1), context.getString(R.string.prayer_hail_mary_standard)))
        }
    }
    
    return list
}
