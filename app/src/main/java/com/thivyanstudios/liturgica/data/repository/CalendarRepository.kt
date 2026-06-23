package com.thivyanstudios.liturgica.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.thivyanstudios.liturgica.data.local.LiturgicalEventDao
import com.thivyanstudios.liturgica.data.model.LiturgicalEvent
import com.thivyanstudios.liturgica.data.model.MissaletteData
import com.thivyanstudios.liturgica.data.parser.IcsParser
import com.thivyanstudios.liturgica.data.remote.CalendarApiService
import com.thivyanstudios.liturgica.data.remote.MissaletteScraper
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId

/**
 * Repository class that manages the liturgical calendar data.
 */
class CalendarRepository(
    private val calendarDao: LiturgicalEventDao,
    private val apiService: CalendarApiService,
    private val icsParser: IcsParser,
    private val missaletteScraper: MissaletteScraper = MissaletteScraper()
) {
    /**
     * Returns a [Flow] of [PagingData] containing all liturgical events starting from the specified date.
     */
    fun getAllEventsPaged(fromDate: LocalDate = LocalDate.now()): Flow<PagingData<LiturgicalEvent>> {
        val startTimestamp = fromDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return Pager(
            config = PagingConfig(
                pageSize = 30,
                enablePlaceholders = false,
                prefetchDistance = 15,
                initialLoadSize = 60
            ),
            pagingSourceFactory = { calendarDao.getAllEventsFrom(startTimestamp) }
        ).flow
    }

    /**
     * Returns a [Flow] of [PagingData] containing daily liturgical events starting from the specified date.
     */
    fun getDailyEventsPaged(fromDate: LocalDate = LocalDate.now()): Flow<PagingData<LiturgicalEvent>> {
        val startTimestamp = fromDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        return Pager(
            config = PagingConfig(
                pageSize = 30,
                enablePlaceholders = false,
                prefetchDistance = 15,
                initialLoadSize = 60
            ),
            pagingSourceFactory = { calendarDao.getDailyEventsFrom(startTimestamp) }
        ).flow
    }

    /**
     * Refreshes the liturgical events by fetching and parsing an ICS file.
     */
    suspend fun refreshEvents(icsUrl: String): Result<Unit> {
        return try {
            val response = apiService.fetchIcs(icsUrl)
            if (response.isSuccessful) {
                val body = response.body()?.string()
                if (body != null) {
                    val events = icsParser.parse(body)
                    if (events.isNotEmpty()) {
                        val starredIds = calendarDao.getStarredEventIds().toSet()
                        val updatedEvents = events.map { event ->
                            if (starredIds.contains(event.uid)) {
                                event.copy(isStarred = true)
                            } else {
                                event
                            }
                        }
                        calendarDao.replaceEvents(updatedEvents)
                        Result.success(Unit)
                    } else {
                        Result.failure(Exception("No events found in ICS file"))
                    }
                } else {
                    Result.failure(Exception("Response body is empty"))
                }
            } else {
                Result.failure(Exception("Failed to fetch ICS: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getEventById(uid: String): LiturgicalEvent? {
        return calendarDao.getEventByUid(uid)
    }

    suspend fun toggleStar(uid: String, isStarred: Boolean) {
        calendarDao.updateStarredStatus(uid, isStarred)
    }

    fun getStarredEventsPaged(): Flow<PagingData<LiturgicalEvent>> {
        return Pager(
            config = PagingConfig(pageSize = 30, enablePlaceholders = false),
            pagingSourceFactory = { calendarDao.getStarredEventsPaged() }
        ).flow
    }

    fun searchEventsPaged(query: String): Flow<PagingData<LiturgicalEvent>> {
        return Pager(
            config = PagingConfig(pageSize = 30, enablePlaceholders = false),
            pagingSourceFactory = { calendarDao.searchEvents(query) }
        ).flow
    }

    suspend fun getMissalette(url: String): MissaletteData? {
        return missaletteScraper.fetchMissalette(url)
    }
}
