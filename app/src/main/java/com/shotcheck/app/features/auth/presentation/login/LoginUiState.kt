package com.shotcheck.app.features.auth.presentation.login

import com.shotcheck.app.domain.model.Sesion

data class LoginUiState(
    val cargando: Boolean = false,
    val elementos: List<Sesion> = emptyList(),
    val mensajeError: String? = null,
    val usuario: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val mostrarContrasena: Boolean = false,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val rol: String? = null,
    val sesionIniciada: Boolean = false
)
