package com.thivyanstudios.liturgica

import android.content.Context
import com.thivyanstudios.liturgica.data.local.LiturgicaDatabase
import com.thivyanstudios.liturgica.data.parser.IcsParser
import com.thivyanstudios.liturgica.data.remote.CalendarApiService
import com.thivyanstudios.liturgica.data.repository.CalendarRepository
import com.thivyanstudios.liturgica.data.repository.UserPreferencesRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

/**
 * A simple dependency container for the application.
 * Provides singleton-like access to shared repositories and services.
 */
class DependencyContainer(context: Context) {

    private val database = LiturgicaDatabase.getDatabase(context)
    
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://localhost/") // Placeholder, @Url handles dynamic links
        .client(OkHttpClient())
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    private val apiService = retrofit.create(CalendarApiService::class.java)

    val userPreferencesRepository = UserPreferencesRepository(context)
    
    val calendarRepository = CalendarRepository(
        calendarDao = database.liturgicalEventDao(),
        apiService = apiService,
        icsParser = IcsParser()
    )
}
