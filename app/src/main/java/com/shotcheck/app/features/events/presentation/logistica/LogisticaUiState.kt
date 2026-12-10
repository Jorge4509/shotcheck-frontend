package com.shotcheck.app.features.events.presentation.logistica

import com.shotcheck.app.domain.model.Evento

data class LogisticaUiState(
    val cargando: Boolean = true,
    val elementos: List<Evento> = emptyList(),
    val evento: Evento? = null,
    val mensajeError: String? = null,
) {
    val nombreLugar: String get() = evento?.nombre ?: ""
    val direccion: String get() = evento?.ubicacion ?: ""
    val telefonoValido: Boolean get() = (evento?.telefono?.length ?: 0) >= 8
}
