package com.shotcheck.app.features.auth.presentation.otp

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shotcheck.app.domain.repository.SesionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class OtpViewModel @Inject constructor(
    private val repositorio: SesionRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val email: String = savedStateHandle.get<String>("email").orEmpty()

    private val _uiState = MutableStateFlow(OtpUiState(email = email))
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    fun onCodigo(v: String) = _uiState.update { it.copy(codigo = v.filter { c -> c.isDigit() }.take(6), mensajeError = null) }

    fun verificar() {
        val s = _uiState.value
        if (s.cargando) return
        if (s.codigo.length < 4) {
            _uiState.update { it.copy(mensajeError = "Ingresa el código OTP") }
            return
        }
        _uiState.update { it.copy(cargando = true, mensajeError = null) }
        viewModelScope.launch {
            repositorio.verificarOtp(s.email, s.codigo).fold(
                onSuccess = { _uiState.update { it.copy(cargando = false, verificado = true) } },
                onFailure = { e -> _uiState.update { it.copy(cargando = false, mensajeError = e.message ?: "Código incorrecto o expirado") } }
            )
        }
    }

    fun reenviar() {
        val s = _uiState.value
        if (s.cargando) return
        _uiState.update { it.copy(cargando = true, mensajeError = null, mensajeInfo = null) }
        viewModelScope.launch {
            repositorio.reenviarOtp(s.email).fold(
                onSuccess = { msg -> _uiState.update { it.copy(cargando = false, mensajeInfo = msg) } },
                onFailure = { e -> _uiState.update { it.copy(cargando = false, mensajeError = e.message ?: "No se pudo reenviar el código") } }
            )
        }
    }
}
