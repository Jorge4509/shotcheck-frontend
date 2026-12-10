package com.shotcheck.app.features.products.data.model

import kotlinx.serialization.Serializable

@Serializable
data class CreateEquipmentRequestDto(
    val name: String,
    val groupName: String? = null,
    val description: String? = null,
    val quantity: Int? = null,
    val status: String = "INCOMPLETE",
    val imageUrls: List<String> = emptyList(),
    val locationLabel: String? = null,
)

@Serializable
data class UpdateEquipmentRequestDto(
    val name: String,
    val groupName: String? = null,
    val description: String? = null,
    val quantity: Int? = null,
    val status: String = "INCOMPLETE",
    val imageUrls: List<String> = emptyList(),
    val locationLabel: String? = null,
)

@Serializable
data class EquipmentResponseDto(
    val id: String = "",
    val name: String = "",
    val groupName: String? = null,
    val description: String? = null,
    val quantity: Int? = null,
    val status: String = "INCOMPLETE",
    val imageUrls: List<String> = emptyList(),
    val locationLabel: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)
