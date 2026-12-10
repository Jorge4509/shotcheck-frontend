package com.shotcheck.app.features.auth.presentation.recuperar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shotcheck.app.domain.repository.SesionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RecuperarViewModel @Inject constructor(
    private val repositorio: SesionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarUiState())
    val uiState: StateFlow<RecuperarUiState> = _uiState.asStateFlow()

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun onCorreo(valor: String) = _uiState.update {
        it.copy(correo = valor.filter { c -> !c.isWhitespace() }, errorCorreo = null, mensajeError = null, mensajeExito = null)
    }

    fun enviarEnlace() {
        val correo = _uiState.value.correo.trim()
        if (!emailRegex.matches(correo)) {
            _uiState.update { it.copy(errorCorreo = "Correo incorrecto") }
            return
        }
        _uiState.update { it.copy(cargando = true, mensajeError = null, mensajeExito = null) }
        viewModelScope.launch {
            repositorio.enviarEnlaceRecuperacion(correo).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(cargando = false, mensajeExito = "Si el correo está registrado, te enviamos un enlace para restablecer tu contraseña")
                    }
                    delay(1200)
                    _uiState.update { it.copy(navegarALogin = true) }
                },
                onFailure = {
                    _uiState.update { it.copy(cargando = false, mensajeError = "No se pudo enviar el enlace. Revisa tu conexión e inténtalo de nuevo") }
                }
            )
        }
    }
}
