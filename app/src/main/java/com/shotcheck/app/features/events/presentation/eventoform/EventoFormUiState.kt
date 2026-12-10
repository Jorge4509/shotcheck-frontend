package com.shotcheck.app.features.events.presentation.eventoform

import com.shotcheck.app.domain.model.EstadoEvento
import com.shotcheck.app.domain.model.Producto

data class ErroresEvento(
    val nombre: String? = null,
    val cliente: String? = null,
    val telefono: String? = null,
    val ubicacion: String? = null,
    val tipoEquipo: String? = null,
    val fecha: String? = null,
    val hora: String? = null,
) {
    val hayErrores: Boolean get() = listOf(nombre, cliente, telefono, ubicacion, tipoEquipo, fecha, hora).any { it != null }
}

data class EventoFormUiState(
    val esEdicion: Boolean = false,
    val cargando: Boolean = false,
    val guardado: Boolean = false,
    val rol: String? = null,
    val nombre: String = "",
    val cliente: String = "",
    val telefono: String = "",
    val ubicacion: String = "",
    val productoId: Long? = null,
    val productoTitulo: String = "",
    val fechaMillis: Long? = null,
    val hora12: Int = 8,
    val minuto: Int = 0,
    val esPm: Boolean = false,
    val horaMinutos: Int? = null,
    val notas: String = "",
    val tomas: List<String> = emptyList(),
    val elementos: List<Producto> = emptyList(),
    val dropdownAbierto: Boolean = false,
    val busquedaProducto: String = "",
    val dialogoTomaVisible: Boolean = false,
    val nuevaToma: String = "",
    val errorToma: String? = null,
    val errores: ErroresEvento = ErroresEvento(),
    val mensajeError: String? = null,
    val estadoEvento: String = EstadoEvento.PENDIENTE,
) {
    val productosFiltrados: List<Producto>
        get() {
            val q = busquedaProducto.trim()
            return if (q.isEmpty()) elementos else elementos.filter { it.titulo.contains(q, ignoreCase = true) }
        }
}
