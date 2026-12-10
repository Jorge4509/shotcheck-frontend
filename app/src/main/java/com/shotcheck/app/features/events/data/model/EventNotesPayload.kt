package com.shotcheck.app.features.events.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class EventNotesPayload(
    val cliente: String = "",
    val telefono: String = "",
    val ubicacion: String = "",
    val notas: String = "",
)

object EventNotesCodec {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    fun encode(cliente: String, telefono: String, ubicacion: String, notas: String): String {
        val payload = EventNotesPayload(
            cliente = cliente.trim(),
            telefono = telefono.trim(),
            ubicacion = ubicacion.trim(),
            notas = notas.trim(),
        )
        return json.encodeToString(EventNotesPayload.serializer(), payload)
    }

    fun decode(raw: String?): EventNotesPayload {
        val value = raw.orEmpty().trim()
        if (value.isBlank()) return EventNotesPayload()
        return runCatching { json.decodeFromString(EventNotesPayload.serializer(), value) }
            .getOrElse {
                // Compatibilidad: notas antiguas en texto plano
                EventNotesPayload(notas = raw.orEmpty())
            }
    }
}
