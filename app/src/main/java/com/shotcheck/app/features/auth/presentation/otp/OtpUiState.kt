package com.shotcheck.app.features.auth.presentation.otp

data class OtpUiState(
    val email: String = "",
    val codigo: String = "",
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeInfo: String? = null,
    val verificado: Boolean = false,
)
