package com.thivyanstudios.liturgica.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Standard Liturgical Colors for the Roman Rite.
 * These are resolved in the UI layer to allow for "Gold" vs "White" flexibility.
 */
enum class LiturgicalColorType {
    WHITE,
    GOLD,
    RED,
    GREEN,
    VIOLET,
    ROSE,
    BLACK,
    BLUE,
    UNKNOWN
}

object LiturgicalTheme {
    /**
     * Maps the abstract LiturgicalColorType to a specific Compose Color.
     * This is where we solve the "White vs Gold" problem.
     */
    fun getColor(type: LiturgicalColorType): Color {
        return when (type) {
            LiturgicalColorType.WHITE -> Color(0xFFFFFFFF) // Pure White
            LiturgicalColorType.GOLD -> Color(0xFFFBC02D)  // Majestic Gold
            
            LiturgicalColorType.RED -> Color(0xFFD32F2F)
            LiturgicalColorType.GREEN -> Color(0xFF388E3C)
            LiturgicalColorType.VIOLET -> Color(0xFF7F00FF)
            LiturgicalColorType.ROSE -> Color(0xFFF06292)
            LiturgicalColorType.BLACK -> Color(0xFF212121)
            LiturgicalColorType.BLUE -> Color(0xFF2196F3)
            LiturgicalColorType.UNKNOWN -> Color(0xFF388E3C)
        }
    }
}
