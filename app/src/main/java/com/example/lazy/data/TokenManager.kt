package com.example.lazy.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "secure_user_prefs")

class TokenManager private constructor(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_auth_token")
        private var instance: TokenManager? = null

        fun getInstance(context: Context): TokenManager {
            return instance ?: synchronized(this) {
                instance ?: TokenManager(context.applicationContext).also { instance = it }
            }
        }
    }

    val tokenFlow: Flow<String?> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[TOKEN_KEY]
        }

    suspend fun saveToken(token: String) {
        try {
            context.dataStore.edit { preferences ->
                preferences[TOKEN_KEY] = token
            }
        } catch (e: IOException) {
            // Log the error or handle it appropriately
            throw TokenStorageException("Failed to save token", e)
        }
    }

    suspend fun clearToken() {
        try {
            context.dataStore.edit { preferences ->
                preferences.remove(TOKEN_KEY)
            }
        } catch (e: IOException) {
            throw TokenStorageException("Failed to clear token", e)
        }
    }

    suspend fun getToken(): String? {
        return try {
            context.dataStore.data
                .catch { emit(emptyPreferences()) }
                .map { it[TOKEN_KEY] }
                .first()
        } catch (e: Exception) {
            null
        }
    }

    class TokenStorageException(message: String, cause: Throwable) : Exception(message, cause)
}