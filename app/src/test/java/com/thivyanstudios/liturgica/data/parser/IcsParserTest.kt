package com.thivyanstudios.liturgica.data.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class IcsParserTest {

    @Test
    fun `parse simple ICS content`() {
        val icsContent = """
            BEGIN:VCALENDAR
            VERSION:2.0
            PRODID:-//Example Corp//NONSGML My Product//EN
            BEGIN:VEVENT
            UID:12345
            DTSTART:20231225T100000Z
            DTEND:20231225T110000Z
            SUMMARY:Christmas Mass
            DESCRIPTION:A beautiful Christmas celebration.
            LOCATION:St. Peter's Basilica
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()

        val parser = IcsParser()
        val events = parser.parse(icsContent)

        assertEquals(1, events.size)
        val event = events[0]
        assertEquals("12345", event.uid)
        assertEquals("Christmas Mass", event.summary)
        assertEquals("A beautiful Christmas celebration.", event.description)
        assertEquals("St. Peter's Basilica", event.location)
    }

    @Test
    fun `parse all day event`() {
        val icsContent = """
            BEGIN:VCALENDAR
            BEGIN:VEVENT
            UID:all-day-1
            DTSTART:20231225
            SUMMARY:Christmas Day
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()

        val parser = IcsParser()
        val events = parser.parse(icsContent)

        assertEquals(1, events.size)
        assertEquals("Christmas Day", events[0].summary)
        assertNotNull(events[0].startDateTimestamp)
    }

    @Test
    fun `parse folded lines`() {
        val icsContent = """
            BEGIN:VCALENDAR
            BEGIN:VEVENT
            UID:folded
            DTSTART:20231225
            SUMMARY:This is a very long sum
             mary that is folded.
            END:VEVENT
            END:VCALENDAR
        """.trimIndent()

        val parser = IcsParser()
        val events = parser.parse(icsContent)

        assertEquals(1, events.size)
        assertEquals("This is a very long summary that is folded.", events[0].summary)
    }
}
