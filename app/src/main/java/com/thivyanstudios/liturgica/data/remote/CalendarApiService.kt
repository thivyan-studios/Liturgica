package com.thivyanstudios.liturgica.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Url

/**
 * Retrofit service interface for fetching calendar data from a remote URL.
 */
interface CalendarApiService {
    /**
     * Fetches the ICS file content from the provided [url].
     */
    @GET
    suspend fun fetchIcs(@Url url: String): Response<ResponseBody>
}
