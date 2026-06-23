package com.thivyanstudios.liturgica.data.local

import androidx.paging.PagingSource
import androidx.room.*
import com.thivyanstudios.liturgica.data.model.LiturgicalEvent

/**
 * Data Access Object for the liturgical_events table.
 * Handles database operations for storing, retrieving, and searching liturgical events.
 */
@Dao
interface LiturgicalEventDao {
    /**
     * Retrieves all events starting from the given timestamp, ordered by date.
     */
    @Query("SELECT * FROM liturgical_events WHERE startDateTimestamp >= :todayStart ORDER BY startDateTimestamp ASC, uid ASC")
    fun getAllEventsFrom(todayStart: Long): PagingSource<Int, LiturgicalEvent>

    /**
     * Retrieves primary daily events starting from the given timestamp.
     * Uses grouping to prefer a single representative event per day.
     */
    @Query("""
        SELECT * FROM liturgical_events 
        WHERE uid IN (
            SELECT uid FROM liturgical_events 
            WHERE startDateTimestamp >= :todayStart 
            GROUP BY (startDateTimestamp / 86400000)
        ) 
        ORDER BY startDateTimestamp ASC, uid ASC
    """)
    fun getDailyEventsFrom(todayStart: Long): PagingSource<Int, LiturgicalEvent>

    /**
     * Inserts a list of events into the database, replacing duplicates.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<LiturgicalEvent>)

    /**
     * Deletes all events from the database.
     */
    @Query("DELETE FROM liturgical_events")
    suspend fun clearAllEvents()

    /**
     * Replaces all events in the database with a new list in a single transaction.
     */
    @Transaction
    suspend fun replaceEvents(events: List<LiturgicalEvent>) {
        clearAllEvents()
        insertEvents(events)
    }

    /**
     * Retrieves a specific event by its unique identifier.
     */
    @Query("SELECT * FROM liturgical_events WHERE uid = :uid")
    suspend fun getEventByUid(uid: String): LiturgicalEvent?

    /**
     * Updates the starred (favorite) status of a specific event.
     */
    @Query("UPDATE liturgical_events SET isStarred = :isStarred WHERE uid = :uid")
    suspend fun updateStarredStatus(uid: String, isStarred: Boolean)

    /**
     * Retrieves all starred events, paged and ordered by date.
     */
    @Query("SELECT * FROM liturgical_events WHERE isStarred = 1 ORDER BY startDateTimestamp ASC, uid ASC")
    fun getStarredEventsPaged(): PagingSource<Int, LiturgicalEvent>

    /**
     * Searches for events by summary or category, returning paged results.
     */
    @Query("SELECT * FROM liturgical_events WHERE summary LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY startDateTimestamp ASC, uid ASC")
    fun searchEvents(query: String): PagingSource<Int, LiturgicalEvent>

    /**
     * Retrieves only the unique identifiers of all starred events.
     */
    @Query("SELECT uid FROM liturgical_events WHERE isStarred = 1")
    suspend fun getStarredEventIds(): List<String>
}
