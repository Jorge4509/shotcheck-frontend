package com.shotcheck.app.domain.repository

import com.shotcheck.app.domain.model.Equipo
import com.shotcheck.app.domain.model.EquipoEvento
import com.shotcheck.app.domain.model.Evento
import com.shotcheck.app.domain.model.Producto
import com.shotcheck.app.domain.model.Sesion
import com.shotcheck.app.domain.model.Toma
import kotlinx.coroutines.flow.Flow

interface SesionRepository {
    val sesion: Flow<Sesion?>
    suspend fun iniciarSesion(correo: String, contrasena: String): Result<Sesion>
    suspend fun registrar(correo: String, contrasena: String, rol: String, aceptaTerminos: Boolean): Result<Unit>
    suspend fun verificarOtp(correo: String, codigo: String): Result<Sesion>
    suspend fun reenviarOtp(correo: String): Result<String>
    suspend fun cerrarSesion()
    suspend fun enviarEnlaceRecuperacion(correo: String): Result<Unit>
}

interface EventoRepository {
    fun observarEventos(): Flow<List<Evento>>
    fun observarEvento(id: Long): Flow<Evento?>
    suspend fun obtenerEvento(id: Long): Evento?
    suspend fun obtenerTomas(eventoId: Long): List<String>
    fun observarTomas(eventoId: Long): Flow<List<Toma>>
    fun observarEquipo(eventoId: Long): Flow<List<EquipoEvento>>
    suspend fun guardarEvento(evento: Evento, tomas: List<String>): Long
    suspend fun eliminarEvento(id: Long)
    suspend fun marcarToma(tomaId: Long, hecha: Boolean)
    suspend fun marcarEquipo(eventoId: Long, equipoId: Long, listo: Boolean)
    suspend fun iniciarEvento(id: Long)
    suspend fun sincronizar()
}

interface ProductoRepository {
    fun observarProductos(): Flow<List<Producto>>
    fun observarEquipos(): Flow<List<Equipo>>
    suspend fun crearEquipo(nombre: String): Equipo
    suspend fun crearProducto(titulo: String, precio: Int, equipoIds: List<Long>): Long
    suspend fun subirImagen(localId: Long, bytes: ByteArray, fileName: String): String
    suspend fun eliminarProducto(id: Long)
    suspend fun sincronizar()
    suspend fun obtenerProducto(id: Long): Producto?
    suspend fun actualizarProducto(id: Long, titulo: String, precio: Int): Unit
}

