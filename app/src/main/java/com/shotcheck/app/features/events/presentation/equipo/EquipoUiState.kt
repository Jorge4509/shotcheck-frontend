package com.shotcheck.app.features.events.presentation.equipo

import com.shotcheck.app.domain.model.EquipoEvento
import com.shotcheck.app.domain.model.Evento

data class EquipoUiState(
    val cargando: Boolean = true,
    val elementos: List<EquipoEvento> = emptyList(),
    val evento: Evento? = null,
    val mensajeError: String? = null,
)
