package com.shotcheck.app.features.events.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ShotItemRequestDto(val id: String? = null, val name: String, val status: String? = null)

@Serializable
data class ShotItemResponseDto(val id: String = "", val name: String = "", val status: String = "PENDING")

@Serializable
data class CreateEventRequestDto(
    val name: String,
    val eventDate: String? = null,
    val eventTime: String? = null,
    val equipmentType: String? = null,
    val notes: String? = null,
    val shotItems: List<ShotItemRequestDto>? = null,
)

@Serializable
data class UpdateEventRequestDto(
    val name: String,
    val eventDate: String? = null,
    val eventTime: String? = null,
    val equipmentType: String? = null,
    val notes: String? = null,
    val shotItems: List<ShotItemRequestDto>? = null,
)

@Serializable
data class EventResponseDto(
    val id: String = "",
    val name: String = "",
    val eventDate: String? = null,
    val eventTime: String? = null,
    val equipmentType: String? = null,
    val notes: String? = null,
    val shotItems: List<ShotItemResponseDto> = emptyList(),
    val totalItems: Int = 0,
    val completedItems: Int = 0,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)
