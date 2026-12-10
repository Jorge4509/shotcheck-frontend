package com.shotcheck.app.features.events.data.repository

import com.shotcheck.app.core.network.api.EventApiService
import com.shotcheck.app.core.network.executeApiCall
import com.shotcheck.app.core.network.executeUnitApiCall
import com.shotcheck.app.domain.model.EquipoEvento
import com.shotcheck.app.domain.model.EstadoEvento
import com.shotcheck.app.domain.model.Evento
import com.shotcheck.app.domain.model.Toma
import com.shotcheck.app.domain.repository.EventoRepository
import com.shotcheck.app.features.events.data.model.CreateEventRequestDto
import com.shotcheck.app.features.events.data.model.EventNotesCodec
import com.shotcheck.app.features.events.data.model.EventResponseDto
import com.shotcheck.app.features.events.data.model.ShotItemRequestDto
import com.shotcheck.app.features.events.data.model.UpdateEventRequestDto
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json

@Singleton
class EventoRepositoryImpl @Inject constructor(
    private val api: EventApiService,
    private val json: Json,
) : EventoRepository {

    private val eventos = MutableStateFlow<List<Evento>>(emptyList())
    private val tomasPorEvento = MutableStateFlow<Map<Long, List<Toma>>>(emptyMap())
    private val equipoPorEvento = MutableStateFlow<Map<Long, List<EquipoEvento>>>(emptyMap())
    private val idPorLocal = mutableMapOf<Long, String>()
    private val localPorId = mutableMapOf<String, Long>()

    override fun observarEventos(): Flow<List<Evento>> = eventos
    override fun observarEvento(id: Long): Flow<Evento?> = eventos.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun obtenerEvento(id: Long): Evento? {
        if (eventos.value.isEmpty()) runCatching { sincronizar() }
        var remoteId = idPorLocal[id]
        if (remoteId == null) {
            runCatching { sincronizar() }
            remoteId = idPorLocal[id]
        }
        if (remoteId == null) return eventos.value.firstOrNull { it.id == id }
        val res = executeApiCall(json) { api.getEvent(remoteId) }
        return res.getOrNull()?.let { dto ->
            val mapped = dto.toDomain()
            upsert(mapped, dto.shotItems.map { it.toDomain(mapped.id) })
            mapped
        } ?: eventos.value.firstOrNull { it.id == id }
    }

    override suspend fun obtenerTomas(eventoId: Long): List<String> {
        if (tomasPorEvento.value[eventoId] == null) obtenerEvento(eventoId)
        return tomasPorEvento.value[eventoId].orEmpty().map { it.texto }
    }

    override fun observarTomas(eventoId: Long): Flow<List<Toma>> = tomasPorEvento.map { it[eventoId].orEmpty() }
    override fun observarEquipo(eventoId: Long): Flow<List<EquipoEvento>> = equipoPorEvento.map { it[eventoId].orEmpty() }

    override suspend fun guardarEvento(evento: Evento, tomas: List<String>): Long {
        val bodyItems = tomas.map { ShotItemRequestDto(name = it) }
        val remoteId = idPorLocal[evento.id]
        val notesJson = EventNotesCodec.encode(
            cliente = evento.cliente,
            telefono = evento.telefono,
            ubicacion = evento.ubicacion,
            notas = evento.notas,
        )
        val result = if (remoteId == null) {
            executeApiCall(json) {
                api.createEvent(CreateEventRequestDto(name = evento.nombre.trim(), eventDate = evento.fechaMillis.toIsoDate(), eventTime = evento.horaMinutos.toIsoTime(), equipmentType = evento.productoTitulo.takeIf { it.isNotBlank() }, notes = notesJson, shotItems = bodyItems))
            }
        } else {
            executeApiCall(json) {
                api.updateEvent(remoteId, UpdateEventRequestDto(name = evento.nombre.trim(), eventDate = evento.fechaMillis.toIsoDate(), eventTime = evento.horaMinutos.toIsoTime(), equipmentType = evento.productoTitulo.takeIf { it.isNotBlank() }, notes = notesJson, shotItems = bodyItems))
            }
        }
        return result.fold(onSuccess = { dto ->
            val mapped = dto.toDomain(existing = eventos.value.firstOrNull { idPorLocal[it.id] == dto.id })
            val merged = mapped.copy(
                cliente = evento.cliente,
                telefono = evento.telefono,
                ubicacion = evento.ubicacion,
                notas = evento.notas,
                productoId = evento.productoId,
                estado = if (evento.id == 0L) EstadoEvento.PENDIENTE else (eventos.value.firstOrNull { it.id == mapped.id }?.estado ?: evento.estado)
            )
            upsert(merged, dto.shotItems.map { it.toDomain(merged.id) })
            if (evento.id != 0L) { val prev = equipoPorEvento.value[evento.id]; if (prev != null) equipoPorEvento.update { it + (merged.id to prev) } }
            merged.id
        }, onFailure = { throw it })
    }

    override suspend fun eliminarEvento(id: Long) {
        val remoteId = idPorLocal[id] ?: return
        executeUnitApiCall(json) { api.deleteEvent(remoteId) }.onSuccess {
            eventos.update { list -> list.filterNot { it.id == id } }
            tomasPorEvento.update { it - id }
            equipoPorEvento.update { it - id }
            idPorLocal.remove(id)
            localPorId.remove(remoteId)
        }.getOrThrow()
    }

    override suspend fun marcarEquipo(eventoId: Long, equipoId: Long, listo: Boolean) {
        equipoPorEvento.update { map -> map + (eventoId to map[eventoId].orEmpty().map { if (it.equipoId == equipoId) it.copy(listo = listo) else it }) }
        refrescarConteoEquipo(eventoId)
    }

    override suspend fun marcarToma(tomaId: Long, hecha: Boolean) {
        val eventoId = tomasPorEvento.value.entries.firstOrNull { (_, list) -> list.any { it.id == tomaId } }?.key ?: return
        tomasPorEvento.update { map -> map + (eventoId to map[eventoId].orEmpty().map { if (it.id == tomaId) it.copy(hecha = hecha) else it }) }
    }

    override suspend fun iniciarEvento(id: Long) {
        eventos.update { list -> list.map { if (it.id == id) it.copy(estado = EstadoEvento.EN_CURSO) else it } }
    }

    override suspend fun sincronizar() {
        val res = executeApiCall(json) { api.getEvents() }
        res.onSuccess { dtos ->
            val mapped = dtos.map { dto ->
                val existing = eventos.value.firstOrNull { idPorLocal[it.id] == dto.id }
                val evento = dto.toDomain(existing)
                evento to dto.shotItems.map { it.toDomain(evento.id) }
            }
            val nuevosIds = mapped.map { it.first.id }.toSet()
            eventos.value = mapped.map { it.first }
            tomasPorEvento.value = mapped.associate { it.first.id to it.second }
            equipoPorEvento.update { old -> old.filterKeys { it in nuevosIds } }
        }.getOrThrow()
    }

    private fun upsert(evento: Evento, tomas: List<Toma>) {
        eventos.update { list -> val idx = list.indexOfFirst { it.id == evento.id }; if (idx >= 0) list.toMutableList().also { it[idx] = evento } else list + evento }
        tomasPorEvento.update { it + (evento.id to tomas) }
    }

    private fun refrescarConteoEquipo(eventoId: Long) {
        val equipo = equipoPorEvento.value[eventoId].orEmpty()
        eventos.update { list -> list.map { if (it.id == eventoId) it.copy(equipoTotal = equipo.size, equipoListos = equipo.count { e -> e.listo }) else it } }
    }

    private fun EventResponseDto.toDomain(existing: Evento? = null): Evento {
        val localId = localPorId[id] ?: existing?.id ?: stableLocalId(id)
        localPorId[id] = localId
        idPorLocal[localId] = id
        val payload = EventNotesCodec.decode(notes)
        val cliente = payload.cliente.ifBlank { existing?.cliente ?: "" }
        val telefono = payload.telefono.ifBlank { existing?.telefono ?: "" }
        val ubicacion = payload.ubicacion.ifBlank { existing?.ubicacion ?: "" }
        val notasLimpias = payload.notas.ifBlank { if (payload.cliente.isBlank() && payload.telefono.isBlank() && payload.ubicacion.isBlank()) notes.orEmpty() else "" }
        return Evento(
            id = localId,
            nombre = name,
            cliente = cliente,
            telefono = telefono,
            ubicacion = ubicacion,
            productoId = existing?.productoId ?: 0L,
            productoTitulo = equipmentType ?: existing?.productoTitulo ?: "",
            fechaMillis = eventDate?.toMillis() ?: existing?.fechaMillis ?: 0L,
            horaMinutos = eventTime?.toMinutesOfDay() ?: existing?.horaMinutos ?: 0,
            notas = notasLimpias,
            estado = existing?.estado ?: EstadoEvento.PENDIENTE,
            equipoTotal = existing?.equipoTotal ?: 0,
            equipoListos = existing?.equipoListos ?: 0,
        )
    }

    private fun com.shotcheck.app.features.events.data.model.ShotItemResponseDto.toDomain(eventoId: Long): Toma =
        Toma(id = stableLocalId(id.ifBlank { "$eventoId-$name" }), eventoId = eventoId, texto = name, hecha = status.equals("COMPLETED", true) || status.equals("DONE", true) || status.equals("HECHA", true))

    private fun stableLocalId(value: String): Long {
        val uuid = runCatching { UUID.fromString(value) }.getOrNull()
        val raw = uuid?.mostSignificantBits?.xor(uuid.leastSignificantBits) ?: value.hashCode().toLong()
        val positive = if (raw == Long.MIN_VALUE) 1L else kotlin.math.abs(raw)
        return if (positive == 0L) 1L else positive
    }

    private fun String.toMillis(): Long = runCatching { LocalDate.parse(this).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() }.getOrDefault(0L)
    private fun String.toMinutesOfDay(): Int = runCatching { val t = LocalTime.parse(this); t.hour * 60 + t.minute }.getOrDefault(0)
    private fun Long.toIsoDate(): String? = runCatching { if (this <= 0L) return null; java.time.Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate().toString() }.getOrNull()
    private fun Int.toIsoTime(): String? = runCatching { if (this < 0) return null; "%02d:%02d".format((this / 60).coerceIn(0, 23), (this % 60).coerceIn(0, 59)) }.getOrNull()
}
