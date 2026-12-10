package com.shotcheck.app.features.events.presentation.equipo

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shotcheck.app.domain.repository.EventoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class EquipoViewModel @Inject constructor(
    private val eventoRepository: EventoRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val eventoId: Long = savedStateHandle.get<Long>("eventoId") ?: 0L

    val uiState: StateFlow<EquipoUiState> = combine(
        eventoRepository.observarEquipo(eventoId),
        eventoRepository.observarEvento(eventoId)
    ) { equipo, evento ->
        EquipoUiState(cargando = false, elementos = equipo, evento = evento)
    }.catch {
        emit(EquipoUiState(cargando = false, mensajeError = "No se pudo cargar el equipo"))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EquipoUiState())

    init { viewModelScope.launch { runCatching { eventoRepository.obtenerEvento(eventoId) } } }

    fun marcar(equipoId: Long, listo: Boolean) {
        viewModelScope.launch { runCatching { eventoRepository.marcarEquipo(eventoId, equipoId, listo) } }
    }
}
