package com.thivyanstudios.liturgica.data.remote

import com.thivyanstudios.liturgica.data.model.MissaletteData
import com.thivyanstudios.liturgica.data.model.Reading
import org.jsoup.Jsoup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Scraper utility to extract liturgical readings and prayers from web pages.
 * Tailored for common Catholic liturgical resources (e.g., Universalis).
 */
class MissaletteScraper {
    /**
     * Fetches and parses missalette data from the provided [url].
     * Performs network operations on [Dispatchers.IO].
     * 
     * @param url The webpage URL to scrape.
     * @return [MissaletteData] if successful, or null otherwise.
     */
    suspend fun fetchMissalette(url: String): MissaletteData? = withContext(Dispatchers.IO) {
        try {
            val doc = Jsoup.connect(url).get()
            val title = doc.select(".day").text().ifEmpty { doc.title() }
            
            val body = doc.body()
            
            /**
             * Helper to extract a reading section based on its heading.
             */
            fun extractReading(headingText: String): Reading? {
                val header = body.select("h2, h3, b").find { it.text().contains(headingText, ignoreCase = true) }
                if (header != null) {
                    var content = ""
                    var current = header.nextElementSibling()
                    val reference = header.select("i, span.ref").text()
                    
                    while (current != null && !current.tagName().startsWith("h")) {
                        content += current.text() + "\n\n"
                        current = current.nextElementSibling()
                    }
                    return Reading(
                        title = headingText,
                        reference = reference,
                        text = content.trim()
                    )
                }
                return null
            }

            MissaletteData(
                title = title,
                firstReading = extractReading("First Reading"),
                psalm = extractReading("Responsorial Psalm"),
                secondReading = extractReading("Second Reading"),
                gospel = extractReading("Gospel"),
                collect = body.select(".collect, .prayer").text().ifEmpty { null },
                sourceUrl = url
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
