package com.shotcheck.app.features.products.presentation.productoform

import com.shotcheck.app.domain.model.Equipo

data class ImagenPendiente(
    val bytes: ByteArray,
    val nombreArchivo: String,
    val nombre: String = "Imagen",
)

data class ProductoFormUiState(
    val productoId: Long? = null,
    val titulo: String = "",
    val precio: String = "",
    val errorTitulo: String? = null,
    val errorPrecio: String? = null,
    val elementos: List<Equipo> = emptyList(),
    val seleccionados: Set<Long> = emptySet(),
    val selectorVisible: Boolean = false,
    val nuevoEquipoVisible: Boolean = false,
    val nombreNuevoEquipo: String = "",
    val errorNuevoEquipo: String? = null,
    val cargando: Boolean = false,
    val guardado: Boolean = false,
    val mensajeError: String? = null,
    val mensajeExito: String? = null,
    val rol: String? = null,
    val imagenes: List<ImagenPendiente> = emptyList(),
    val imagenExistenteUrl: String? = null,
    val subiendoImagen: Boolean = false,
    val indiceDetalle: Int? = null,
) {
    val esEdicion: Boolean get() = productoId != null
    val equiposSeleccionados: List<Equipo> get() = elementos.filter { it.id in seleccionados }
}
