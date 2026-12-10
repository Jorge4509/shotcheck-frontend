package com.shotcheck.app.features.events.presentation.eventos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shotcheck.app.domain.model.Roles
import com.shotcheck.app.domain.repository.EventoRepository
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
class EventosViewModel @Inject constructor(
    private val eventoRepository: EventoRepository,
    sesionRepository: SesionRepository
) : ViewModel() {

    private val busqueda = MutableStateFlow("")
    private val expandidos = MutableStateFlow<Set<Long>>(emptySet())
    private val mensajeError = MutableStateFlow<String?>(null)
    private val cargando = MutableStateFlow(false)

    val uiState: StateFlow<EventosUiState> = combine(
        eventoRepository.observarEventos(),
        sesionRepository.sesion,
        busqueda,
        expandidos,
        combine(mensajeError, cargando) { e, c -> e to c }
    ) { eventos, sesion, q, abiertos, (error, loading) ->
        val texto = q.trim()
        EventosUiState(
            cargando = loading,
            elementos = eventos.filter { texto.isEmpty() || it.nombre.contains(texto, ignoreCase = true) || it.cliente.contains(texto, ignoreCase = true) },
            busqueda = q,
            expandidos = abiertos,
            rol = sesion?.rol,
            puedeEditar = sesion?.rol == Roles.ADMIN,
            mensajeError = error
        )
    }.catch {
        emit(EventosUiState(cargando = false, mensajeError = "No se pudieron cargar los eventos"))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EventosUiState())

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            cargando.value = true
            runCatching { eventoRepository.sincronizar() }
                .onFailure { mensajeError.value = it.message ?: "No se pudieron cargar los eventos" }
                .onSuccess { mensajeError.value = null }
            cargando.value = false
        }
    }

    fun onBusqueda(texto: String) { busqueda.value = texto }
    fun alternarExpandido(id: Long) { expandidos.update { if (id in it) it - id else it + id } }
    fun iniciarEvento(id: Long, alTerminar: () -> Unit) {
        viewModelScope.launch { runCatching { eventoRepository.iniciarEvento(id) }; alTerminar() }
    }
}
