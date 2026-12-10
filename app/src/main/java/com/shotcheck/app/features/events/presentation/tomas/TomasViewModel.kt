package com.shotcheck.app.features.events.presentation.tomas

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
class TomasViewModel @Inject constructor(
    private val eventoRepository: EventoRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val eventoId: Long = savedStateHandle.get<Long>("eventoId") ?: 0L

    val uiState: StateFlow<TomasUiState> = combine(
        eventoRepository.observarTomas(eventoId),
        eventoRepository.observarEvento(eventoId)
    ) { tomas, evento ->
        TomasUiState(cargando = false, elementos = tomas, evento = evento)
    }.catch {
        emit(TomasUiState(cargando = false, mensajeError = "No se pudieron cargar las tomas"))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TomasUiState())

    init { viewModelScope.launch { runCatching { eventoRepository.obtenerEvento(eventoId) } } }

    fun marcar(tomaId: Long, hecha: Boolean) {
        viewModelScope.launch { runCatching { eventoRepository.marcarToma(tomaId, hecha) } }
    }
}
