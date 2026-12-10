package com.shotcheck.app.features.products.presentation.productos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shotcheck.app.domain.model.Roles
import com.shotcheck.app.domain.repository.ProductoRepository
import com.shotcheck.app.domain.repository.SesionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ProductosViewModel @Inject constructor(
    private val productoRepository: ProductoRepository,
    sesionRepository: SesionRepository
) : ViewModel() {

    private val busqueda = MutableStateFlow("")
    private val expandidos = MutableStateFlow<Set<Long>>(emptySet())
    private val mensajeError = MutableStateFlow<String?>(null)
    private val cargando = MutableStateFlow(false)

    val uiState: StateFlow<ProductosUiState> = combine(
        productoRepository.observarProductos(),
        sesionRepository.sesion,
        busqueda,
        expandidos,
        combine(mensajeError, cargando) { e, c -> e to c }
    ) { productos, sesion, q, abiertos, (error, loading) ->
        ProductosUiState(
            cargando = loading,
            elementos = productos.filter { q.isBlank() || it.titulo.contains(q.trim(), ignoreCase = true) },
            busqueda = q,
            expandidos = abiertos,
            rol = sesion?.rol,
            puedeEditar = sesion?.rol == Roles.ADMIN,
            mensajeError = error
        )
    }.catch { emit(ProductosUiState(cargando = false, mensajeError = "No se pudieron cargar los productos")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProductosUiState())

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            cargando.value = true
            runCatching { productoRepository.sincronizar() }
                .onFailure { mensajeError.value = it.message ?: "No se pudieron cargar los productos" }
                .onSuccess { mensajeError.value = null }
            cargando.value = false
        }
    }

    fun onBusqueda(texto: String) { busqueda.value = texto }
    fun alternarExpandido(id: Long) { expandidos.update { if (id in it) it - id else it + id } }
    fun eliminar(id: Long) {
        if (uiState.value.rol != Roles.ADMIN) return
        viewModelScope.launch { runCatching { productoRepository.eliminarProducto(id) }.onFailure { mensajeError.value = it.message ?: "No se pudo eliminar" } }
    }
}
