package com.shotcheck.app.features.events.presentation.eventos

import com.shotcheck.app.domain.model.Evento

data class EventosUiState(
    val cargando: Boolean = true,
    val elementos: List<Evento> = emptyList(),
    val busqueda: String = "",
    val expandidos: Set<Long> = emptySet(),
    val rol: String? = null,
    val puedeEditar: Boolean = false,
    val mensajeError: String? = null,
)
