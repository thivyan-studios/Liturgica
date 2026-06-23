package com.thivyanstudios.liturgica.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.thivyanstudios.liturgica.domain.LiturgicalRuleEngine
import com.thivyanstudios.liturgica.ui.theme.LiturgicalColorType

/**
 * Represents a liturgical event in the Catholic calendar.
 * This class stores event details and delegates liturgical rule logic to [LiturgicalRuleEngine].
 */
@Entity(
    tableName = "liturgical_events",
    indices = [
        androidx.room.Index(value = ["startDateTimestamp"]),
        androidx.room.Index(value = ["isStarred"])
    ]
)
data class LiturgicalEvent(
    @PrimaryKey
    val uid: String,
    val summary: String,
    val description: String?,
    val startDateTimestamp: Long,
    val endDateTimestamp: Long,
    val location: String?,
    val category: String? = null,
    val isStarred: Boolean = false,
    val massLink: String? = null,
    val officeLink: String? = null,
    val readingsLink: String? = null
) {
    /**
     * Extracts a clean first letter for the monogram, skipping common liturgical prefixes.
     */
    fun getMonogramLetter(): String {
        val prefixes = listOf("st.", "st ", "ss.", "ss ", "saint ", "pope ", "blessed ", "bl. ", "the ")
        var cleanSummary = summary.trim()
        val lowerSummary = cleanSummary.lowercase()

        for (prefix in prefixes) {
            if (lowerSummary.startsWith(prefix)) {
                cleanSummary = cleanSummary.substring(prefix.length).trim()
                val secondaryLower = cleanSummary.lowercase()
                for (innerPrefix in prefixes) {
                    if (secondaryLower.startsWith(innerPrefix)) {
                        cleanSummary = cleanSummary.substring(innerPrefix.length).trim()
                        break
                    }
                }
                break
            }
        }
        return cleanSummary.firstOrNull()?.toString()?.uppercase() ?: ""
    }

    /**
     * Determines the liturgical color for this event.
     */
    fun getLiturgicalColor(): LiturgicalColorType {
        return LiturgicalRuleEngine.getColorType(summary, category)
    }

    /**
     * Checks if this event is a Holy Day of Obligation.
     */
    fun isHolyDayOfObligation(): Boolean {
        return LiturgicalRuleEngine.isHolyDayOfObligation(summary)
    }

    /**
     * Returns fasting or abstinence requirements for the event.
     */
    fun getFastingRequirement(): String? {
        return LiturgicalRuleEngine.getFastingRequirement(summary)
    }
    
    // Legacy support
    fun getLiturgicalColorType(): String = getLiturgicalColor().name
}
