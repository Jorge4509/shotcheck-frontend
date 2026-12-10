package com.shotcheck.app.core.network.api

import com.shotcheck.app.features.events.data.model.CreateEventRequestDto
import com.shotcheck.app.features.events.data.model.EventResponseDto
import com.shotcheck.app.features.events.data.model.UpdateEventRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface EventApiService {
    @GET("api/v1/events")
    suspend fun getEvents(): Response<List<EventResponseDto>>

    @GET("api/v1/events/{eventId}")
    suspend fun getEvent(@Path("eventId") eventId: String): Response<EventResponseDto>

    @POST("api/v1/events")
    suspend fun createEvent(@Body request: CreateEventRequestDto): Response<EventResponseDto>

    @PUT("api/v1/events/{eventId}")
    suspend fun updateEvent(@Path("eventId") eventId: String, @Body request: UpdateEventRequestDto): Response<EventResponseDto>

    @DELETE("api/v1/events/{eventId}")
    suspend fun deleteEvent(@Path("eventId") eventId: String): Response<Unit>
}
