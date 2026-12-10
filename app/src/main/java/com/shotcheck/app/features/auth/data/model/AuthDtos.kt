package com.shotcheck.app.features.auth.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long = 0,
    val userId: String = "",
    val email: String = "",
    val role: String = "",
)

typealias LoginResponse = AuthResponse

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val role: String,
    val termsAccepted: Boolean,
)

@Serializable
data class RegisterResponse(
    val userId: String = "",
    val email: String = "",
    val role: String = "",
    val verified: Boolean = false,
)

@Serializable
data class VerifyOtpRequest(val email: String, val code: String)

@Serializable
data class ResendOtpRequest(val email: String)

@Serializable
data class RecoverPasswordRequest(val email: String)

@Serializable
data class ResetPasswordRequest(val email: String, val code: String, val newPassword: String)

@Serializable
data class MessageResponseDto(val message: String = "")
