package com.shotcheck.app.features.auth.presentation.register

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
class RegisterViewModel @Inject constructor(
    private val repositorio: SesionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun onCorreo(v: String) = _uiState.update { it.copy(correo = v.filter { c -> !c.isWhitespace() }, errorCorreo = null, mensajeError = null) }
    fun onContrasena(v: String) = _uiState.update { it.copy(contrasena = v, errorContrasena = null, mensajeError = null) }
    fun onMostrarContrasena() = _uiState.update { it.copy(mostrarContrasena = !it.mostrarContrasena) }
    fun onRol(rol: String) = _uiState.update { it.copy(rol = rol) }
    fun onTerminos(v: Boolean) = _uiState.update { it.copy(aceptaTerminos = v, mensajeError = null) }

    fun registrar() {
        val s = _uiState.value
        if (s.cargando) return
        val errorCorreo = if (!emailRegex.matches(s.correo.trim())) "Correo incorrecto" else null
        val errorContrasena = if (s.contrasena.length < 8) "La contraseña debe tener mínimo 8 caracteres" else null
        if (errorCorreo != null || errorContrasena != null) {
            _uiState.update { it.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena) }
            return
        }
        if (!s.aceptaTerminos) {
            _uiState.update { it.copy(mensajeError = "Debes aceptar los Términos y Condiciones para continuar") }
            return
        }
        _uiState.update { it.copy(cargando = true, mensajeError = null) }
        viewModelScope.launch {
            repositorio.registrar(s.correo, s.contrasena, s.rol, s.aceptaTerminos).fold(
                onSuccess = { _uiState.update { it.copy(cargando = false, registroExitoso = true) } },
                onFailure = { e -> _uiState.update { it.copy(cargando = false, mensajeError = e.message ?: "No se pudo registrar") } }
            )
        }
    }
}
