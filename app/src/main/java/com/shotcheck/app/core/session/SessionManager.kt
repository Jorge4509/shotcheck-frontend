package com.shotcheck.app.core.session

import kotlinx.coroutines.flow.Flow

data class SessionSnapshot(
    val accessToken: String? = null,
    val userId: String? = null,
    val email: String? = null,
    val role: String? = null,
)

interface SessionManager {
    val authToken: Flow<String?>
    val session: Flow<SessionSnapshot>
    val isLoggedIn: Flow<Boolean>
    suspend fun saveSession(accessToken: String, userId: String, email: String, role: String)
    suspend fun saveAuthToken(token: String)
    suspend fun clearSession()
}
