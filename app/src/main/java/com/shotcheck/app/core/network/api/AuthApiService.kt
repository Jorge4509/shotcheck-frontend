package com.shotcheck.app.core.network.api

import com.shotcheck.app.features.auth.data.model.AuthResponse
import com.shotcheck.app.features.auth.data.model.LoginRequest
import com.shotcheck.app.features.auth.data.model.LoginResponse
import com.shotcheck.app.features.auth.data.model.MessageResponseDto
import com.shotcheck.app.features.auth.data.model.RecoverPasswordRequest
import com.shotcheck.app.features.auth.data.model.RegisterRequest
import com.shotcheck.app.features.auth.data.model.RegisterResponse
import com.shotcheck.app.features.auth.data.model.ResendOtpRequest
import com.shotcheck.app.features.auth.data.model.ResetPasswordRequest
import com.shotcheck.app.features.auth.data.model.VerifyOtpRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("api/v1/auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<AuthResponse>

    @POST("api/v1/auth/resend-otp")
    suspend fun resendOtp(@Body request: ResendOtpRequest): Response<MessageResponseDto>

    @POST("api/v1/auth/recover-password")
    suspend fun recoverPassword(@Body request: RecoverPasswordRequest): Response<MessageResponseDto>

    @POST("api/v1/auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<MessageResponseDto>
}
