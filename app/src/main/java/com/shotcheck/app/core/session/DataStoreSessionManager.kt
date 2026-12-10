package com.shotcheck.app.core.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val SESSION_DATASTORE_NAME = "session"
private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = SESSION_DATASTORE_NAME)

@Singleton
class DataStoreSessionManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SessionManager {

    private val dataStore: DataStore<Preferences>
        get() = context.sessionDataStore

    override val session: Flow<SessionSnapshot> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            SessionSnapshot(
                accessToken = prefs[AUTH_TOKEN],
                userId = prefs[USER_ID],
                email = prefs[EMAIL],
                role = prefs[ROLE],
            )
        }

    override val authToken: Flow<String?> = session.map { it.accessToken }
    override val isLoggedIn: Flow<Boolean> = authToken.map { !it.isNullOrBlank() }

    override suspend fun saveSession(accessToken: String, userId: String, email: String, role: String) {
        dataStore.edit {
            it[AUTH_TOKEN] = accessToken
            it[USER_ID] = userId
            it[EMAIL] = email
            it[ROLE] = role
        }
    }

    override suspend fun saveAuthToken(token: String) {
        dataStore.edit { it[AUTH_TOKEN] = token }
    }

    override suspend fun clearSession() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val USER_ID = stringPreferencesKey("user_id")
        val EMAIL = stringPreferencesKey("email")
        val ROLE = stringPreferencesKey("role")
    }
}
