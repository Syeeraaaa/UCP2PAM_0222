
package com.example.ternakku.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore(
    name = "session_ternakku"
)

data class DataSession(
    val token: String,
    val username: String
)

class SessionManager(
    private val context: Context
) {
    private val tokenKey =
        stringPreferencesKey("token")

    private val usernameKey =
        stringPreferencesKey("username")

    val session: Flow<DataSession?> =
        context.dataStore.data.map { preferences ->

            val token = preferences[tokenKey]

            if (token != null) {
                DataSession(
                    token = token,
                    username = preferences[usernameKey] ?: ""
                )
            } else {
                null
            }
        }

    suspend fun saveSession(
        token: String,
        username: String
    ) {
        context.dataStore.edit { preferences ->
            preferences[tokenKey] = token
            preferences[usernameKey] = username
        }
    }

    suspend fun getToken(): String? {
        return session.first()?.token
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
