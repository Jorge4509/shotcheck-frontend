package com.shotcheck.app.features.auth.presentation.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shotcheck.app.domain.model.Sesion
import com.shotcheck.app.domain.repository.SesionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppUiState(
    val cargando: Boolean = true,
    val sesion: Sesion? = null,
    val mensajeError: String? = null
) {
    val puedeEditar: Boolean get() = sesion?.puedeEditar == true
}

@HiltViewModel
class AppViewModel @Inject constructor(
    private val sesionRepository: SesionRepository
) : ViewModel() {

    val uiState: StateFlow<AppUiState> = sesionRepository.sesion
        .map { AppUiState(cargando = false, sesion = it) }
        .catch { emit(AppUiState(cargando = false, mensajeError = "No se pudo leer la sesión")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppUiState())

    fun cerrarSesion() {
        viewModelScope.launch { sesionRepository.cerrarSesion() }
    }
}
