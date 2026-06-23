package com.thivyanstudios.liturgica.data.model

/**
 * Data model representing the readings and prayers for a specific liturgical celebration (Mass).
 */
data class MissaletteData(
    /** The title or name of the liturgical day. */
    val title: String,
    /** The opening prayer (Collect) of the Mass. */
    val collect: String? = null,
    /** The first scriptural reading. */
    val firstReading: Reading? = null,
    /** The responsorial psalm. */
    val psalm: Reading? = null,
    /** The second scriptural reading (usually on Sundays and Solemnities). */
    val secondReading: Reading? = null,
    /** The Gospel reading. */
    val gospel: Reading? = null,
    /** The source URL from which this data was scraped. */
    val sourceUrl: String
)

/**
 * Represents a single scriptural reading or prayer section.
 */
data class Reading(
    /** The title of the reading (e.g., "First Reading"). */
    val title: String,
    /** The scriptural reference (e.g., "Isaiah 52:7-10"). */
    val reference: String,
    /** The full text of the reading. */
    val text: String
)
