package com.dailybox.management.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {

    companion object {
        private val AUTH_TOKEN_KEY = stringPreferencesKey(
            name = "auth_token"
        )

        private val IS_LOGGED_IN_KEY = booleanPreferencesKey(
            name = "is_logged_in"
        )
    }

    val authToken: Flow<String?> = dataStore.data.map { preference ->
        preference[AUTH_TOKEN_KEY]
    }

    val isLoggedIn: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN_KEY] ?: false
    }

    suspend fun saveSession(token: String) {
        dataStore.edit { preferences ->
            preferences[AUTH_TOKEN_KEY] = token
            preferences[IS_LOGGED_IN_KEY] = true
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(AUTH_TOKEN_KEY)
            preferences[IS_LOGGED_IN_KEY] = false
        }
    }


}
