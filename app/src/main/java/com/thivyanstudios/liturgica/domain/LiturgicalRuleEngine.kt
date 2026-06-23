package com.thivyanstudios.liturgica.domain

import com.thivyanstudios.liturgica.ui.theme.LiturgicalColorType

/**
 * Engine that encapsulates the rules of the liturgical calendar.
 * It determines colors, holy days, and fasting requirements based on event metadata.
 */
object LiturgicalRuleEngine {

    /**
     * Determines the liturgical color for an event based on its summary and category.
     */
    fun getColorType(summary: String, category: String?): LiturgicalColorType {
        val summaryLower = summary.lowercase()
        val cat = category?.lowercase() ?: ""
        val combined = "$summaryLower $cat"

        return when {
            // 1. Emoji overrides (explicit intent from calendar creator)
            summary.contains("⚪") || summary.contains("⬜") -> LiturgicalColorType.WHITE
            summary.contains("🟡") || summary.contains("👑") -> LiturgicalColorType.GOLD
            summary.contains("🔴") || summary.contains("🔥") || summary.contains("🩸") -> LiturgicalColorType.RED
            summary.contains("🟢") -> LiturgicalColorType.GREEN
            summary.contains("🟣") || summary.contains("✝️") -> LiturgicalColorType.VIOLET
            summary.contains("💗") || summary.contains("🌸") -> LiturgicalColorType.ROSE
            summary.contains("⚫") -> LiturgicalColorType.BLACK
            summary.contains("🔵") -> LiturgicalColorType.BLUE

            // 2. Explicit category matching
            cat.contains("white") -> LiturgicalColorType.WHITE
            cat.contains("gold") -> LiturgicalColorType.GOLD
            cat.contains("red") -> LiturgicalColorType.RED
            cat.contains("green") -> LiturgicalColorType.GREEN
            cat.contains("violet") || cat.contains("purple") -> LiturgicalColorType.VIOLET
            cat.contains("rose") || cat.contains("pink") -> LiturgicalColorType.ROSE
            cat.contains("black") -> LiturgicalColorType.BLACK

            // 3. Keyword-based matching
            combined.contains("gaudete") || combined.contains("laetare") -> LiturgicalColorType.ROSE
            combined.contains("immaculate conception") -> LiturgicalColorType.BLUE
            
            combined.contains("pentecost") || combined.contains("martyr") ||
            combined.contains("blood") || combined.contains("passion") ||
            combined.contains("apostle") || combined.contains("evangelist") -> LiturgicalColorType.RED

            combined.contains("christmas") || combined.contains("easter") ||
            combined.contains("resurrection") || combined.contains("ascension") ||
            combined.contains("epiphany") || combined.contains("mary") ||
            combined.contains("assumption") || combined.contains("st.") ||
            combined.contains("saint") || combined.contains("pope") ||
            combined.contains("lord") || combined.contains("doctor") ||
            combined.contains("virgin") -> LiturgicalColorType.GOLD

            combined.contains("advent") || combined.contains("lent") ||
            combined.contains("ash wednesday") || combined.contains("penitential") ||
            combined.contains("vigil") -> LiturgicalColorType.VIOLET

            combined.contains("all souls") -> LiturgicalColorType.BLACK
            combined.contains("ordinary time") -> LiturgicalColorType.GREEN

            else -> LiturgicalColorType.UNKNOWN
        }
    }

    /**
     * Checks if the event is a Holy Day of Obligation.
     */
    fun isHolyDayOfObligation(summary: String): Boolean {
        val keywords = summary.lowercase()
        return when {
            keywords.contains("christmas") || keywords.contains("nativity of our lord") -> true
            keywords.contains("ascension") -> true
            keywords.contains("assumption") && keywords.contains("mary") -> true
            keywords.contains("all saints") -> true
            keywords.contains("immaculate conception") -> true
            keywords.contains("mary, mother of god") || 
            (keywords.contains("octave") && keywords.contains("christmas") && keywords.contains("mary")) -> true
            else -> false
        }
    }

    /**
     * Returns fasting or abstinence requirements.
     */
    fun getFastingRequirement(summary: String): String? {
        val keywords = summary.lowercase()
        return when {
            keywords.contains("ash wednesday") || keywords.contains("good friday") -> "Fast & Abstinence"
            keywords.contains("friday") && (keywords.contains("lent") || keywords.contains("passion")) -> "Abstinence"
            else -> null
        }
    }
}
