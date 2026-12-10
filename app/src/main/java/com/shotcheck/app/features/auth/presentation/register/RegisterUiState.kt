package com.shotcheck.app.features.auth.presentation.register

data class RegisterUiState(
    val correo: String = "",
    val contrasena: String = "",
    val mostrarContrasena: Boolean = false,
    val rol: String = "MEMBER",
    val aceptaTerminos: Boolean = false,
    val cargando: Boolean = false,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val mensajeError: String? = null,
    val registroExitoso: Boolean = false,
)
