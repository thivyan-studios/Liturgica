package com.thivyanstudios.liturgica.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        val ICS_URL_KEY = stringPreferencesKey("ics_url")
    }

    val icsUrl: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[ICS_URL_KEY]
        }

    suspend fun saveIcsUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[ICS_URL_KEY] = url
        }
    }
}
