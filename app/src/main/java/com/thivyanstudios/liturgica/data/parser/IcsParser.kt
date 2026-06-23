package com.thivyanstudios.liturgica.data.parser

import com.thivyanstudios.liturgica.data.model.LiturgicalEvent
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID

/**
 * Parser for iCalendar (ICS) files.
 * Extracts [LiturgicalEvent] objects from raw ICS string content.
 * Handles line unfolding and parsing of event properties like summary, description, and dates.
 * Also includes specialized logic to extract liturgical links (Mass, Office, Readings) from the description.
 */
class IcsParser {

    private val dateOnlyFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")
    private val dateTimeUtcFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")
    private val dateTimeLocalFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")

    /**
     * Parses the provided ICS content and returns a list of [LiturgicalEvent]s.
     */
    fun parse(icsContent: String): List<LiturgicalEvent> {
        val events = mutableListOf<LiturgicalEvent>()
        val lines = unfoldLines(icsContent)

        var currentEventLines = mutableListOf<String>()
        var inEvent = false

        for (line in lines) {
            when {
                line.startsWith("BEGIN:VEVENT") -> {
                    inEvent = true
                    currentEventLines = mutableListOf()
                }
                line.startsWith("END:VEVENT") -> {
                    if (inEvent) {
                        parseEvent(currentEventLines)?.let { events.add(it) }
                    }
                    inEvent = false
                }
                inEvent -> {
                    currentEventLines.add(line)
                }
            }
        }
        return events
    }

    /**
     * Handles line folding in ICS files (where long lines are broken with a leading space).
     */
    private fun unfoldLines(content: String): List<String> {
        val unfoldedLines = mutableListOf<String>()
        val lines = content.lines()
        var currentLine = ""

        for (line in lines) {
            if (line.startsWith(" ") || line.startsWith("\t")) {
                currentLine += line.substring(1)
            } else {
                if (currentLine.isNotEmpty()) {
                    unfoldedLines.add(currentLine)
                }
                currentLine = line
            }
        }
        if (currentLine.isNotEmpty()) {
            unfoldedLines.add(currentLine)
        }
        return unfoldedLines
    }

    /**
     * Parses a single VEVENT block.
     */
    private fun parseEvent(lines: List<String>): LiturgicalEvent? {
        var uid = ""
        var summary = ""
        var description: String? = null
        var startDateStr = ""
        var endDateStr = ""
        var location: String? = null
        var categories: String? = null
        
        var massLink: String? = null
        var officeLink: String? = null
        var readingsLink: String? = null

        for (line in lines) {
            val colonIndex = line.indexOf(':')
            if (colonIndex == -1) continue

            val keyPart = line.substring(0, colonIndex)
            val value = line.substring(colonIndex + 1).replace("\\n", "\n").replace("\\,", ",")

            val key = keyPart.split(';')[0]

            when (key) {
                "UID" -> uid = value
                "SUMMARY" -> summary = value
                "DESCRIPTION" -> {
                    // Extract specialized links from description field if present.
                    // Format example: [Mass]: https://...
                    val massRegex = Regex("\\[Mass]:?\\s*(https?://\\S+)")
                    val officeRegex = Regex("\\[Office]:?\\s*(https?://\\S+)")
                    val readingsRegex = Regex("\\[Readings]:?\\s*(https?://\\S+)")

                    massLink = massRegex.find(value)?.groupValues?.get(1)
                    officeLink = officeRegex.find(value)?.groupValues?.get(1)
                    readingsLink = readingsRegex.find(value)?.groupValues?.get(1)

                    // Clean the description by removing the link metadata markers.
                    description = value.replace(Regex("\\[\\w+]\\s*https?://\\S+"), "")
                        .replace(Regex("\\[\\w+]"), "")
                        .trim()
                }
                "DTSTART" -> startDateStr = value
                "DTEND" -> endDateStr = value
                "LOCATION" -> location = value
                "CATEGORIES" -> categories = value
            }
        }

        if (summary.isEmpty()) return null
        if (uid.isEmpty()) uid = UUID.randomUUID().toString()

        val startTimestamp = parseDate(startDateStr) ?: return null
        val endTimestamp = parseDate(endDateStr) ?: startTimestamp + 86400000 // Default to 1 day if end date missing

        return LiturgicalEvent(
            uid = uid,
            summary = summary,
            description = description,
            startDateTimestamp = startTimestamp,
            endDateTimestamp = endTimestamp,
            location = location,
            category = categories,
            massLink = massLink,
            officeLink = officeLink,
            readingsLink = readingsLink
        )
    }

    /**
     * Converts an ICS date string (UTC, Local, or Date-only) to a millisecond timestamp.
     */
    private fun parseDate(dateStr: String): Long? {
        if (dateStr.isEmpty()) return null
        return try {
            when {
                dateStr.endsWith("Z") -> {
                    LocalDateTime.parse(dateStr, dateTimeUtcFormatter).toInstant(ZoneOffset.UTC).toEpochMilli()
                }
                dateStr.contains("T") -> {
                    LocalDateTime.parse(dateStr, dateTimeLocalFormatter).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                }
                else -> {
                    // Date only format
                    LocalDate.parse(dateStr, dateOnlyFormatter).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}
