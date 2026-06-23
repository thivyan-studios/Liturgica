package com.thivyanstudios.liturgica.ui.motion

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntOffset
import com.thivyanstudios.liturgica.ui.navigation.Destination

/**
 * Liturgical Motion Engine - Panoramic Parallax Edition
 * Centralizes all navigation and shared element animations.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
object MotionEngine {

    // --- Core Animation Specs ---
    
    private val ParallaxSpring = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow
    )

    private val StripeSpring = spring<Rect>(
        dampingRatio = 0.8f,
        stiffness = 300f
    )

    val StripeBoundsTransform = BoundsTransform { _: Rect, _: Rect -> StripeSpring }

    // --- Navigation Transition Logic ---

    /**
     * Custom navigation transitions for liturgical screens.
     * Takes 'Any' to handle generic navigation scene keys.
     */
    fun getNavigationTransition(
        initialKey: Any?,
        targetKey: Any?
    ): ContentTransform {
        return when {
            // Dashboard -> Details
            initialKey is Destination.Dashboard && targetKey is Destination.EventDetails -> {
                parallaxForward()
            }
            // Details -> Dashboard
            initialKey is Destination.EventDetails && targetKey is Destination.Dashboard -> {
                parallaxBackward()
            }
            // Default fade for other transitions
            else -> fadeIn() togetherWith fadeOut()
        }
    }

    private fun parallaxForward(): ContentTransform {
        return (slideInHorizontally(animationSpec = ParallaxSpring) { it } + fadeIn(tween(300)))
            .togetherWith(
                slideOutHorizontally(animationSpec = ParallaxSpring) { -it / 3 } + 
                fadeOut(tween(300)) + 
                scaleOut(targetScale = 0.95f)
            )
    }

    private fun parallaxBackward(): ContentTransform {
        return (slideInHorizontally(animationSpec = ParallaxSpring) { -it / 3 } + fadeIn(tween(300)) + scaleIn(initialScale = 0.95f))
            .togetherWith(
                slideOutHorizontally(animationSpec = ParallaxSpring) { it } + fadeOut(tween(300))
            )
    }

    // --- Shared Element Modifiers ---

    @Composable
    fun Modifier.liturgicalStripeAnchor(
        sharedTransitionScope: SharedTransitionScope,
        animatedVisibilityScope: AnimatedVisibilityScope,
        key: String
    ): Modifier {
        return with(sharedTransitionScope) {
            this@liturgicalStripeAnchor.sharedElement(
                rememberSharedContentState(key = "stripe-$key"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = StripeBoundsTransform
            )
        }
    }
}
