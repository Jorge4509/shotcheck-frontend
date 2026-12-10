package com.shotcheck.app.features.products.presentation.productoform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shotcheck.app.domain.model.Roles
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
class ProductoFormViewModel @Inject constructor(
    private val productoRepository: ProductoRepository,
    sesionRepository: SesionRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val productoId: Long? = savedStateHandle.get<Long>("productoId")?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(ProductoFormUiState(productoId = productoId))
    val uiState: StateFlow<ProductoFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { sesionRepository.sesion.collect { ses -> _uiState.update { it.copy(rol = ses?.rol) } } }
        viewModelScope.launch { runCatching { productoRepository.sincronizar() } }
        viewModelScope.launch {
            productoRepository.observarEquipos()
                .catch { _uiState.update { s -> s.copy(mensajeError = "No se pudo cargar el equipamiento") } }
                .collect { lista -> _uiState.update { it.copy(elementos = lista) } }
        }
        if (productoId != null) {
            viewModelScope.launch {
                val p = runCatching { productoRepository.obtenerProducto(productoId) }.getOrNull()
                if (p != null) {
                    _uiState.update {
                        it.copy(
                            titulo = p.titulo,
                            precio = if (p.precio > 0) p.precio.toString() else "",
                            imagenExistenteUrl = p.imageUrl,
                            seleccionados = p.equipos.map { e -> e.id }.toSet(),
                        )
                    }
                }
            }
        }
    }

    fun onTitulo(v: String) = _uiState.update { it.copy(titulo = v.filter { c -> c.isLetter() || c.isDigit() || c == ' ' }.take(60), errorTitulo = null, mensajeError = null) }
    fun onPrecio(v: String) = _uiState.update { it.copy(precio = v.filter { c -> c.isDigit() }.take(8), errorPrecio = null) }
    fun abrirSelector() = _uiState.update { it.copy(selectorVisible = true) }
    fun cerrarSelector() = _uiState.update { it.copy(selectorVisible = false) }
    fun alternarEquipo(id: Long) = _uiState.update { it.copy(seleccionados = if (id in it.seleccionados) it.seleccionados - id else it.seleccionados + id) }
    fun abrirNuevoEquipo() = _uiState.update { it.copy(nuevoEquipoVisible = true, nombreNuevoEquipo = "", errorNuevoEquipo = null) }
    fun cerrarNuevoEquipo() = _uiState.update { it.copy(nuevoEquipoVisible = false, errorNuevoEquipo = null) }
    fun onNombreNuevoEquipo(v: String) = _uiState.update { it.copy(nombreNuevoEquipo = v.take(60), errorNuevoEquipo = null) }

    fun agregarImagen(bytes: ByteArray, nombreArchivo: String) {
        _uiState.update {
            val nuevas = it.imagenes + ImagenPendiente(bytes = bytes, nombreArchivo = nombreArchivo, nombre = "Imagen ${it.imagenes.size + 1}")
            it.copy(imagenes = nuevas, mensajeError = null, indiceDetalle = nuevas.lastIndex)
        }
    }

    fun reemplazarImagen(index: Int, bytes: ByteArray, nombreArchivo: String) {
        _uiState.update { s ->
            val nuevas = s.imagenes.toMutableList()
            if (index in nuevas.indices) nuevas[index] = nuevas[index].copy(bytes = bytes, nombreArchivo = nombreArchivo)
            s.copy(imagenes = nuevas)
        }
    }

    fun reemplazarImagenExistente(bytes: ByteArray, nombreArchivo: String) {
        // para edición: reemplaza la imagen existente por una nueva pendiente
        _uiState.update {
            val nuevas = listOf(ImagenPendiente(bytes = bytes, nombreArchivo = nombreArchivo, nombre = "Imagen 1"))
            it.copy(imagenes = nuevas, imagenExistenteUrl = null, indiceDetalle = 0)
        }
    }

    fun renombrarImagen(index: Int, nombre: String) {
        _uiState.update { s ->
            val nuevas = s.imagenes.toMutableList()
            if (index in nuevas.indices) nuevas[index] = nuevas[index].copy(nombre = nombre.trim().ifBlank { "Imagen" })
            s.copy(imagenes = nuevas)
        }
    }

    fun quitarImagen(index: Int) {
        _uiState.update { s ->
            val nuevas = s.imagenes.filterIndexed { i, _ -> i != index }
            val nuevoIndice = when {
                nuevas.isEmpty() -> null
                s.indiceDetalle == null -> null
                s.indiceDetalle >= nuevas.size -> nuevas.lastIndex
                else -> s.indiceDetalle
            }
            s.copy(imagenes = nuevas, indiceDetalle = if (s.indiceDetalle == index) null else nuevoIndice)
        }
    }

    fun quitarImagenExistente() {
        _uiState.update { it.copy(imagenExistenteUrl = null) }
    }

    fun abrirDetalle(index: Int) = _uiState.update { it.copy(indiceDetalle = index) }
    fun cerrarDetalle() = _uiState.update { it.copy(indiceDetalle = null) }
    fun irDetalleAnterior() = _uiState.update { s -> val i = s.indiceDetalle ?: return@update s; s.copy(indiceDetalle = (i - 1).coerceAtLeast(0)) }
    fun irDetalleSiguiente() = _uiState.update { s -> val i = s.indiceDetalle ?: return@update s; s.copy(indiceDetalle = (i + 1).coerceAtMost((s.imagenes.size - 1).coerceAtLeast(0))) }

    fun crearEquipo() {
        val s = _uiState.value
        if (s.rol != Roles.ADMIN) return
        val nombre = s.nombreNuevoEquipo.trim()
        if (nombre.isBlank()) { _uiState.update { it.copy(errorNuevoEquipo = "Nombre requerido") }; return }
        viewModelScope.launch {
            runCatching { productoRepository.crearEquipo(nombre) }
                .onSuccess { nuevo -> _uiState.update { it.copy(nuevoEquipoVisible = false, seleccionados = it.seleccionados + nuevo.id) } }
                .onFailure { _uiState.update { it.copy(errorNuevoEquipo = "No se pudo crear el equipo") } }
        }
    }

    fun guardar() {
        val s = _uiState.value
        if (s.rol != Roles.ADMIN || s.cargando) return
        val titulo = s.titulo.trim()
        val errorTitulo = if (titulo.isBlank()) "Título requerido" else null
        val errorPrecio = if (s.precio.isBlank()) "Precio requerido" else null
        if (errorTitulo != null || errorPrecio != null) {
            _uiState.update { it.copy(errorTitulo = errorTitulo, errorPrecio = errorPrecio) }
            return
        }
        val duplicado = s.elementos.any { it.nombre.equals(titulo, ignoreCase = true) && it.id != s.productoId }
        if (duplicado) {
            _uiState.update { it.copy(errorTitulo = "Ya existe un equipo con ese nombre", mensajeError = "Ya existe un equipo con ese nombre") }
            return
        }
        _uiState.update { it.copy(cargando = true, mensajeError = null) }
        viewModelScope.launch {
            val resultado = runCatching {
                val id = if (s.productoId == null) {
                    productoRepository.crearProducto(titulo, s.precio.toInt(), s.seleccionados.toList())
                } else {
                    productoRepository.actualizarProducto(s.productoId, titulo, s.precio.toInt())
                    s.productoId
                }
                var errorImagen: String? = null
                if (s.imagenes.isNotEmpty()) {
                    _uiState.update { it.copy(subiendoImagen = true) }
                    s.imagenes.forEach { img ->
                        runCatching { productoRepository.subirImagen(id, img.bytes, img.nombreArchivo) }
                            .onFailure { errorImagen = it.message ?: "No se pudo subir la imagen" }
                    }
                }
                errorImagen
            }
            resultado.onSuccess { errorImagen ->
                val msg = when {
                    errorImagen != null && s.productoId == null -> "Equipo guardado, pero la imagen no se pudo subir"
                    errorImagen != null -> "Equipo actualizado, pero la imagen no se pudo subir"
                    s.productoId == null -> "Equipo guardado exitosamente"
                    else -> "Equipo actualizado exitosamente"
                }
                _uiState.update { it.copy(cargando = false, subiendoImagen = false, guardado = true, mensajeExito = msg, mensajeError = errorImagen) }
            }.onFailure { e ->
                val msg = e.message ?: "No se pudo guardar el equipo"
                val tituloError = if (msg.contains("Ya existe", ignoreCase = true)) msg else null
                _uiState.update { it.copy(cargando = false, subiendoImagen = false, mensajeError = msg, errorTitulo = tituloError ?: it.errorTitulo) }
            }
        }
    }

    fun limpiarMensajeExito() { _uiState.update { it.copy(mensajeExito = null) } }
}
