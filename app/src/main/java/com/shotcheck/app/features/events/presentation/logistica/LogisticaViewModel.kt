package com.shotcheck.app.features.events.presentation.logistica

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shotcheck.app.domain.repository.EventoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class LogisticaViewModel @Inject constructor(
    eventoRepository: EventoRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val eventoId: Long = savedStateHandle.get<Long>("eventoId") ?: 0L

    val uiState: StateFlow<LogisticaUiState> = eventoRepository.observarEvento(eventoId)
        .map { LogisticaUiState(cargando = false, elementos = listOfNotNull(it), evento = it) }
        .catch { emit(LogisticaUiState(cargando = false, mensajeError = "No se pudo cargar la ubicación")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LogisticaUiState())

    init { viewModelScope.launch { runCatching { eventoRepository.obtenerEvento(eventoId) } } }
}
