package com.shotcheck.app.features.products.presentation.productos

import com.shotcheck.app.domain.model.Producto

data class ProductosUiState(
    val cargando: Boolean = true,
    val elementos: List<Producto> = emptyList(),
    val busqueda: String = "",
    val expandidos: Set<Long> = emptySet(),
    val rol: String? = null,
    val puedeEditar: Boolean = false,
    val mensajeError: String? = null,
)
