package com.shotcheck.app.features.auth.presentation.recuperar

data class RecuperarUiState(
    val correo: String = "",
    val cargando: Boolean = false,
    val errorCorreo: String? = null,
    val mensajeError: String? = null,
    val mensajeExito: String? = null,
    val navegarALogin: Boolean = false,
)
