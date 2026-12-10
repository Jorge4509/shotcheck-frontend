package com.shotcheck.app.features.auth.data.repository

import com.shotcheck.app.core.network.ApiException
import com.shotcheck.app.core.network.api.AuthApiService
import com.shotcheck.app.core.network.executeApiCall
import com.shotcheck.app.core.session.SessionManager
import com.shotcheck.app.domain.model.Sesion
import com.shotcheck.app.domain.repository.SesionRepository
import com.shotcheck.app.features.auth.data.model.LoginRequest
import com.shotcheck.app.features.auth.data.model.RecoverPasswordRequest
import com.shotcheck.app.features.auth.data.model.RegisterRequest
import com.shotcheck.app.features.auth.data.model.ResendOtpRequest
import com.shotcheck.app.features.auth.data.model.VerifyOtpRequest
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

@Singleton
class SesionRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val sessionManager: SessionManager,
    private val json: Json,
) : SesionRepository {

    override val sesion: Flow<Sesion?> = sessionManager.session.map { snap ->
        val token = snap.accessToken
        val email = snap.email
        val role = snap.role
        if (token.isNullOrBlank() || email.isNullOrBlank() || role.isNullOrBlank()) null
        else Sesion(usuario = email.substringBefore('@'), correo = email, rol = role.toFrontRole())
    }

    override suspend fun iniciarSesion(correo: String, contrasena: String): Result<Sesion> {
        val result = executeApiCall(json) {
            authApiService.login(LoginRequest(email = correo.trim(), password = contrasena))
        }
        return result.fold(
            onSuccess = { auth ->
                sessionManager.saveSession(auth.accessToken, auth.userId, auth.email, auth.role)
                Result.success(Sesion(usuario = auth.email.substringBefore('@'), correo = auth.email, rol = auth.role.toFrontRole()))
            },
            onFailure = { Result.failure(it) }
        )
    }

    override suspend fun registrar(correo: String, contrasena: String, rol: String, aceptaTerminos: Boolean): Result<Unit> {
        return executeApiCall(json) {
            authApiService.register(
                RegisterRequest(
                    email = correo.trim(),
                    password = contrasena,
                    role = rol.toBackendRole(),
                    termsAccepted = aceptaTerminos,
                )
            )
        }.map { }
    }

    override suspend fun verificarOtp(correo: String, codigo: String): Result<Sesion> {
        val result = executeApiCall(json) {
            authApiService.verifyOtp(VerifyOtpRequest(email = correo.trim(), code = codigo.trim()))
        }
        return result.fold(
            onSuccess = { auth ->
                sessionManager.saveSession(auth.accessToken, auth.userId, auth.email, auth.role)
                Result.success(Sesion(usuario = auth.email.substringBefore('@'), correo = auth.email, rol = auth.role.toFrontRole()))
            },
            onFailure = { Result.failure(it) }
        )
    }

    override suspend fun reenviarOtp(correo: String): Result<String> {
        return executeApiCall(json) { authApiService.resendOtp(ResendOtpRequest(email = correo.trim())) }
            .map { it.message.ifBlank { "Código reenviado" } }
    }

    override suspend fun cerrarSesion() {
        sessionManager.clearSession()
    }

    override suspend fun enviarEnlaceRecuperacion(correo: String): Result<Unit> {
        return executeApiCall(json) { authApiService.recoverPassword(RecoverPasswordRequest(email = correo.trim())) }
            .map { }
    }

    private fun String.toFrontRole(): String = when (uppercase()) {
        "ADMIN" -> "ADMIN"
        "MEMBER", "AYUDANTE" -> "AYUDANTE"
        else -> this
    }

    private fun String.toBackendRole(): String = when (uppercase()) {
        "ADMIN" -> "ADMIN"
        "AYUDANTE", "MEMBER" -> "MEMBER"
        else -> "MEMBER"
    }
}
