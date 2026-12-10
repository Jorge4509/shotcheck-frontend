package com.shotcheck.app.features.auth.presentation.login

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
class LoginViewModel @Inject constructor(
    private val repositorio: SesionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsuario(valor: String) = _uiState.update { it.copy(usuario = valor) }

    fun onCorreo(valor: String) =
        _uiState.update { it.copy(correo = valor.filter { c -> !c.isWhitespace() }, errorCorreo = null, mensajeError = null) }

    fun onContrasena(valor: String) =
        _uiState.update { it.copy(contrasena = valor, errorContrasena = null, mensajeError = null) }

    fun onMostrarContrasena() = _uiState.update { it.copy(mostrarContrasena = !it.mostrarContrasena) }

    fun acceder() {
        val s = _uiState.value
        if (s.cargando) return

        val errorCorreo = if (!s.correo.contains("@")) "Correo incorrecto" else null
        val errorContrasena = if (s.contrasena.isEmpty()) "Contraseña incorrecta" else null
        if (errorCorreo != null || errorContrasena != null) {
            _uiState.update { it.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena) }
            return
        }

        _uiState.update { it.copy(cargando = true, mensajeError = null) }
        viewModelScope.launch {
            repositorio.iniciarSesion(s.correo, s.contrasena).fold(
                onSuccess = { sesion ->
                    _uiState.update {
                        it.copy(cargando = false, rol = sesion.rol, elementos = listOf(sesion), sesionIniciada = true)
                    }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(cargando = false, mensajeError = error.message ?: "No se pudo iniciar sesión") }
                }
            )
        }
    }
}
