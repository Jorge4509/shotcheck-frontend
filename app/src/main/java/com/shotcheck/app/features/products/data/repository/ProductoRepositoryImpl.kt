package com.shotcheck.app.features.products.data.repository

import com.shotcheck.app.core.network.api.EquipmentApiService
import com.shotcheck.app.core.network.executeApiCall
import com.shotcheck.app.core.network.executeUnitApiCall
import com.shotcheck.app.domain.model.Equipo
import com.shotcheck.app.domain.model.Producto
import com.shotcheck.app.domain.repository.ProductoRepository
import com.shotcheck.app.features.products.data.model.CreateEquipmentRequestDto
import com.shotcheck.app.features.products.data.model.EquipmentResponseDto
import com.shotcheck.app.features.products.data.model.UpdateEquipmentRequestDto
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

@Singleton
class ProductoRepositoryImpl @Inject constructor(
    private val api: EquipmentApiService,
    private val json: Json,
) : ProductoRepository {

    private val equipos = MutableStateFlow<List<Equipo>>(emptyList())
    private val idPorLocal = mutableMapOf<Long, String>()
    private val localPorId = mutableMapOf<String, Long>()
    private val precioPorLocal = mutableMapOf<Long, Int>()

    override fun observarProductos(): Flow<List<Producto>> =
        equipos.map { list ->
            val agrupados = linkedMapOf<String, MutableList<Equipo>>()
            list.forEach { e ->
                val key = e.groupName?.trim()?.takeIf { it.isNotBlank() } ?: "eq:${e.id}"
                agrupados.getOrPut(key) { mutableListOf() }.add(e)
            }
            agrupados.map { (_, items) ->
                val primero = items.first()
                val tituloGrupo = primero.groupName?.trim()?.takeIf { it.isNotBlank() } ?: primero.nombre
                val precio = precioPorLocal[primero.id] ?: 0
                Producto(
                    id = primero.id,
                    titulo = tituloGrupo,
                    precio = precio,
                    equipos = items,
                    imageUrl = primero.imageUrl ?: items.firstNotNullOfOrNull { it.imageUrl }
                )
            }
        }

    override fun observarEquipos(): Flow<List<Equipo>> = equipos

    override suspend fun crearEquipo(nombre: String): Equipo {
        val dto = executeApiCall(json) { api.createEquipment(CreateEquipmentRequestDto(name = nombre.trim(), status = "INCOMPLETE")) }.getOrThrow()
        val equipo = dto.toDomain(fallbackNombre = nombre.trim())
        equipos.update { it + equipo }
        return equipo
    }

    override suspend fun crearProducto(titulo: String, precio: Int, equipoIds: List<Long>): Long {
        val nombre = titulo.trim()
        if (equipos.value.any { it.nombre.equals(nombre, ignoreCase = true) }) {
            throw IllegalArgumentException("Ya existe un equipo con ese nombre")
        }
        val resultado = executeApiCall(json) {
            api.createEquipment(CreateEquipmentRequestDto(name = nombre, description = "Precio: $precio", status = "INCOMPLETE"))
        }
        val dto = resultado.getOrElse { e ->
            // Si el backend respondió OK pero sin body parseable, sincronizar y buscar por nombre.
            runCatching { sincronizar() }
            val existente = equipos.value.firstOrNull { it.nombre.equals(nombre, ignoreCase = true) }
            if (existente != null) {
                precioPorLocal[existente.id] = precio
                return existente.id
            }
            throw e
        }
        val equipo = dto.toDomain(fallbackNombre = nombre).let { if (it.nombre.isBlank()) it.copy(nombre = nombre) else it }
        precioPorLocal[equipo.id] = precio
        equipos.update { list -> (list.filterNot { it.id == equipo.id } + equipo) }
        // refrescar desde servidor para quedar alineado con backend
        runCatching { sincronizar() }
        // asegurar que el item exista localmente aunque sync falle o devuelva distinto
        val finalId = equipos.value.firstOrNull { it.nombre.equals(nombre, ignoreCase = true) }?.id ?: equipo.id
        if (equipos.value.none { it.id == finalId }) {
            equipos.update { list -> list + equipo.copy(id = finalId) }
        }
        return finalId
    }

    override suspend fun subirImagen(localId: Long, bytes: ByteArray, fileName: String): String {
        val remoteId = idPorLocal[localId] ?: throw IllegalStateException("No se encontró el equipo creado")
        val body = bytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("file", fileName, body)
        val resultado = executeApiCall(json) { api.uploadEquipmentImage(remoteId, part) }
        val dto = resultado.getOrNull()
        if (dto != null) {
            val actualizado = dto.toDomain(fallbackNombre = equipos.value.firstOrNull { it.id == localId }?.nombre.orEmpty())
            precioPorLocal[actualizado.id] = precioPorLocal[localId] ?: 0
            equipos.update { list -> list.map { if (it.id == actualizado.id || it.id == localId) actualizado.copy(id = localId) else it } }
        } else {
            // si falló parseo pero pudo haberse subido, intentar refrescar
            runCatching { sincronizar() }
            val refreshed = equipos.value.firstOrNull { it.id == localId }
            if (refreshed?.imageUrl.isNullOrBlank()) throw resultado.exceptionOrNull() ?: IllegalStateException("No se pudo subir la imagen")
        }
        // re-sincronizar para tomar imageUrls reales del backend
        runCatching { sincronizar() }
        return equipos.value.firstOrNull { it.id == localId }?.imageUrl.orEmpty()
    }

    override suspend fun eliminarProducto(id: Long) {
        val remoteId = idPorLocal[id] ?: return
        executeUnitApiCall(json) { api.deleteEquipment(remoteId) }.onSuccess {
            equipos.update { list -> list.filterNot { it.id == id } }
            idPorLocal.remove(id)
            localPorId.remove(remoteId)
            precioPorLocal.remove(id)
        }.getOrThrow()
    }

    override suspend fun sincronizar() {
        val res = executeApiCall(json) { api.getEquipment() }
        res.onSuccess { dtos ->
            val nuevos = dtos.map { it.toDomain() }
            // conservar precios conocidos si la descripción no los trae
            nuevos.forEach { e -> if (precioPorLocal[e.id] == null) precioPorLocal[e.id] = extraerPrecio(e.id, dtos) }
            equipos.value = nuevos
        }.getOrThrow()
    }

    override suspend fun obtenerProducto(id: Long): Producto? {
        val e = equipos.value.firstOrNull { it.id == id } ?: return null
        return e.toProducto()
    }

    override suspend fun actualizarProducto(id: Long, titulo: String, precio: Int) {
        val remoteId = idPorLocal[id] ?: throw IllegalStateException("No se encontró el equipo")
        val nombre = titulo.trim()
        if (equipos.value.any { it.id != id && it.nombre.equals(nombre, ignoreCase = true) }) {
            throw IllegalArgumentException("Ya existe un equipo con ese nombre")
        }
        val actual = equipos.value.firstOrNull { it.id == id }
        val dto = executeApiCall(json) {
            api.updateEquipment(
                remoteId,
                UpdateEquipmentRequestDto(
                    name = nombre,
                    description = "Precio: $precio",
                    status = "INCOMPLETE",
                    imageUrls = actual?.imageUrl?.let { listOf(it) } ?: emptyList(),
                )
            )
        }.getOrThrow()
        val actualizado = dto.toDomain(fallbackNombre = nombre).let { if (it.nombre.isBlank()) it.copy(nombre = nombre) else it }
        precioPorLocal[id] = precio
        equipos.update { list -> list.map { if (it.id == id) actualizado.copy(imageUrl = actualizado.imageUrl ?: actual?.imageUrl) else it } }
        runCatching { sincronizar() }
    }

    private fun Equipo.toProducto(): Producto {
        val precio = precioPorLocal[id] ?: 0
        return Producto(id = id, titulo = nombre, precio = precio, equipos = listOf(this), imageUrl = imageUrl)
    }

    private fun extraerPrecio(localId: Long, dtos: List<EquipmentResponseDto>): Int {
        val remoteId = idPorLocal[localId] ?: return 0
        val desc = dtos.firstOrNull { it.id == remoteId }?.description.orEmpty()
        return Regex("""Precio:\s*(\d+)""").find(desc)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
    }

    private fun EquipmentResponseDto.toDomain(fallbackNombre: String = ""): Equipo {
        val safeId = id.ifBlank { UUID.randomUUID().toString() }
        val localId = localPorId[safeId] ?: stableLocalId(safeId)
        localPorId[safeId] = localId
        idPorLocal[localId] = safeId
        val precio = Regex("""Precio:\s*(\d+)""").find(description.orEmpty())?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (precio != null) precioPorLocal[localId] = precio
        val safeName = name.ifBlank { fallbackNombre }
        return Equipo(id = localId, nombre = safeName, imageUrl = imageUrls.firstOrNull(), groupName = groupName)
    }

    private fun stableLocalId(value: String): Long {
        val uuid = runCatching { UUID.fromString(value) }.getOrNull()
        val raw = uuid?.mostSignificantBits?.xor(uuid.leastSignificantBits) ?: value.hashCode().toLong()
        val positive = if (raw == Long.MIN_VALUE) 1L else kotlin.math.abs(raw)
        return if (positive == 0L) 1L else positive
    }
}

