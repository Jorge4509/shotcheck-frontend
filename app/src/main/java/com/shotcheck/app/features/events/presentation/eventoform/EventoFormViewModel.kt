package com.shotcheck.app.features.events.presentation.eventoform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shotcheck.app.domain.model.EstadoEvento
import com.shotcheck.app.domain.model.Evento
import com.shotcheck.app.domain.model.Producto
import com.shotcheck.app.domain.model.Roles
import com.shotcheck.app.domain.repository.EventoRepository
import com.shotcheck.app.domain.repository.ProductoRepository
import com.shotcheck.app.domain.repository.SesionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class EventoFormViewModel @Inject constructor(
    private val eventoRepository: EventoRepository,
    private val productoRepository: ProductoRepository,
    sesionRepository: SesionRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val eventoId: Long? = savedStateHandle.get<Long>("eventoId")?.takeIf { it >= 0 }

    private val _uiState = MutableStateFlow(EventoFormUiState(esEdicion = eventoId != null, cargando = eventoId != null))
    val uiState: StateFlow<EventoFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { sesionRepository.sesion.collect { ses -> _uiState.update { it.copy(rol = ses?.rol) } } }
        viewModelScope.launch { runCatching { productoRepository.sincronizar() } }
        viewModelScope.launch {
            productoRepository.observarProductos()
                .catch { _uiState.update { s -> s.copy(mensajeError = "No se pudieron cargar los tipos de equipo") } }
                .collect { lista -> _uiState.update { it.copy(elementos = lista) } }
        }
        val id = eventoId
        if (id != null) cargarEvento(id)
    }

    private fun cargarEvento(id: Long) {
        viewModelScope.launch {
            val e = runCatching { eventoRepository.obtenerEvento(id) }.getOrNull()
            if (e == null) { _uiState.update { it.copy(cargando = false, mensajeError = "No se encontró el evento") }; return@launch }
            val tomas = runCatching { eventoRepository.obtenerTomas(id) }.getOrDefault(emptyList())
            val h24 = e.horaMinutos / 60
            _uiState.update {
                it.copy(cargando = false, nombre = e.nombre, cliente = e.cliente, telefono = e.telefono, ubicacion = e.ubicacion, productoId = e.productoId, productoTitulo = e.productoTitulo, fechaMillis = e.fechaMillis, hora12 = if (h24 % 12 == 0) 12 else h24 % 12, minuto = e.horaMinutos % 60, esPm = h24 >= 12, horaMinutos = e.horaMinutos, notas = e.notas, tomas = tomas, estadoEvento = e.estado)
            }
        }
    }

    fun onNombre(v: String) = _uiState.update { it.copy(nombre = v.filter { c -> c.isLetter() || c == ' ' }.take(60), errores = it.errores.copy(nombre = null)) }
    fun onCliente(v: String) = _uiState.update { it.copy(cliente = v.filter { c -> c.isLetter() || c == ' ' }.take(60), errores = it.errores.copy(cliente = null)) }
    fun onTelefono(v: String) = _uiState.update { it.copy(telefono = v.filter { c -> c.isDigit() }.take(10), errores = it.errores.copy(telefono = null)) }
    fun onUbicacion(v: String) = _uiState.update { it.copy(ubicacion = v.take(120), errores = it.errores.copy(ubicacion = null)) }
    fun onNotas(v: String) = _uiState.update { it.copy(notas = v.take(300)) }
    fun onFecha(millis: Long) = _uiState.update { it.copy(fechaMillis = millis, errores = it.errores.copy(fecha = null)) }
    fun onHora(hora24: Int, minuto: Int) = _uiState.update { it.copy(hora12 = if (hora24 % 12 == 0) 12 else hora24 % 12, minuto = minuto, esPm = hora24 >= 12, horaMinutos = hora24 * 60 + minuto, errores = it.errores.copy(hora = null)) }
    fun onPeriodo(esPm: Boolean) = _uiState.update {
        val h24 = ((if (esPm) (if (it.hora12 % 12 == 0) 12 else it.hora12 % 12 + 12) else (if (it.hora12 % 12 == 0) 0 else it.hora12 % 12)))
        it.copy(esPm = esPm, horaMinutos = h24 * 60 + it.minuto)
    }

    fun onDropdown(abierto: Boolean) = _uiState.update { it.copy(dropdownAbierto = abierto, busquedaProducto = "") }
    fun onBusquedaProducto(v: String) = _uiState.update { it.copy(busquedaProducto = v) }
    fun onProducto(p: Producto) = _uiState.update { it.copy(productoId = p.id, productoTitulo = p.titulo, dropdownAbierto = false, busquedaProducto = "", errores = it.errores.copy(tipoEquipo = null)) }

    fun abrirDialogoToma() = _uiState.update { it.copy(dialogoTomaVisible = true, nuevaToma = "", errorToma = null) }
    fun cerrarDialogoToma() = _uiState.update { it.copy(dialogoTomaVisible = false, nuevaToma = "", errorToma = null) }
    fun onNuevaToma(v: String) = _uiState.update { it.copy(nuevaToma = v.take(80), errorToma = null) }
    fun agregarToma() {
        val s = _uiState.value
        if (s.rol != Roles.ADMIN) return
        val texto = s.nuevaToma.trim()
        if (texto.isBlank()) { _uiState.update { it.copy(errorToma = "Escribe una toma") }; return }
        if (s.tomas.any { it.equals(texto, true) }) { _uiState.update { it.copy(errorToma = "La toma ya existe") }; return }
        _uiState.update { it.copy(tomas = it.tomas + texto, dialogoTomaVisible = false, nuevaToma = "", errorToma = null) }
    }
    fun quitarToma(indice: Int) {
        if (_uiState.value.rol != Roles.ADMIN) return
        _uiState.update { it.copy(tomas = it.tomas.filterIndexed { i, _ -> i != indice }) }
    }

    fun registrar() {
        val s = _uiState.value
        if (s.rol != Roles.ADMIN || s.cargando) return
        val errores = ErroresEvento(
            nombre = if (s.nombre.trim().isBlank()) "Nombre requerido" else null,
            cliente = if (s.cliente.trim().isBlank()) "Cliente requerido" else null,
            telefono = if (s.telefono.isBlank()) "Teléfono requerido" else null,
            ubicacion = if (s.ubicacion.trim().isBlank()) "Ubicación requerida" else null,
            tipoEquipo = if (s.productoId == null && s.productoTitulo.isBlank()) "Selecciona un tipo de equipo" else null,
            fecha = if (s.fechaMillis == null) "Selecciona una fecha" else null,
            hora = if (s.horaMinutos == null) "Selecciona una hora" else null,
        )
        if (errores.hayErrores) { _uiState.update { it.copy(errores = errores, mensajeError = null) }; return }
        _uiState.update { it.copy(cargando = true, errores = ErroresEvento(), mensajeError = null) }
        viewModelScope.launch {
            runCatching {
                eventoRepository.guardarEvento(
                    Evento(id = eventoId ?: 0L, nombre = s.nombre, cliente = s.cliente, telefono = s.telefono, ubicacion = s.ubicacion, productoId = s.productoId ?: 0L, productoTitulo = s.productoTitulo, fechaMillis = s.fechaMillis!!, horaMinutos = s.horaMinutos!!, notas = s.notas, estado = s.estadoEvento),
                    s.tomas
                )
            }.onSuccess { _uiState.update { it.copy(cargando = false, guardado = true) } }
                .onFailure { _uiState.update { it.copy(cargando = false, mensajeError = "No se pudo guardar el evento") } }
        }
    }

    fun eliminar() {
        val id = eventoId ?: return
        if (_uiState.value.rol != Roles.ADMIN) return
        viewModelScope.launch {
            runCatching { eventoRepository.eliminarEvento(id) }
                .onSuccess { _uiState.update { it.copy(guardado = true) } }
                .onFailure { _uiState.update { it.copy(mensajeError = "No se pudo eliminar el evento") } }
        }
    }
}
