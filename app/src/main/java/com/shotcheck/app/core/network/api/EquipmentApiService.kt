package com.shotcheck.app.core.network.api

import com.shotcheck.app.features.products.data.model.CreateEquipmentRequestDto
import com.shotcheck.app.features.products.data.model.EquipmentResponseDto
import com.shotcheck.app.features.products.data.model.UpdateEquipmentRequestDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface EquipmentApiService {
    @GET("api/v1/equipment")
    suspend fun getEquipment(): Response<List<EquipmentResponseDto>>

    @POST("api/v1/equipment")
    suspend fun createEquipment(@Body request: CreateEquipmentRequestDto): Response<EquipmentResponseDto>

    @PUT("api/v1/equipment/{equipmentId}")
    suspend fun updateEquipment(@Path("equipmentId") equipmentId: String, @Body request: UpdateEquipmentRequestDto): Response<EquipmentResponseDto>

    @DELETE("api/v1/equipment/{equipmentId}")
    suspend fun deleteEquipment(@Path("equipmentId") equipmentId: String): Response<Unit>

    @Multipart
    @POST("api/v1/equipment/{equipmentId}/image")
    suspend fun uploadEquipmentImage(
        @Path("equipmentId") equipmentId: String,
        @Part image: MultipartBody.Part,
    ): Response<EquipmentResponseDto>
}
