package com.shotcheck.app.features.events.presentation.tomas

import com.shotcheck.app.domain.model.Evento
import com.shotcheck.app.domain.model.Toma

data class TomasUiState(
    val cargando: Boolean = true,
    val elementos: List<Toma> = emptyList(),
    val evento: Evento? = null,
    val mensajeError: String? = null,
) {
    val hechas: Int get() = elementos.count { it.hecha }
}
