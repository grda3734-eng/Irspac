package com.reza.irspace.data.network

import com.reza.irspace.data.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("health") suspend fun health(): Response<HealthDto>
    @GET("ready") suspend fun ready(): Response<HealthDto>
    @POST("api/auth/register") suspend fun register(@Body body: AuthRequest): Response<AuthResponse>
    @POST("api/auth/login") suspend fun login(@Body body: AuthRequest): Response<AuthResponse>
    @POST("api/auth/logout") suspend fun logout(): Response<GenericResponse>
    @GET("api/account") suspend fun account(): Response<AccountEnvelope>
    @DELETE("api/account") suspend fun deleteAccount(): Response<Unit>
    @GET("api/usage") suspend fun usage(): Response<UsageEnvelope>
    @GET("api/chats") suspend fun chats(): Response<ChatsResponse>
    @POST("api/chats") suspend fun createChat(@Body body: CreateChatRequest): Response<ChatEnvelope>
    @GET("api/chats/{id}") suspend fun chat(@Path("id") id: String): Response<ChatEnvelope>
    @DELETE("api/chats/{id}") suspend fun deleteChat(@Path("id") id: String): Response<Unit>
    @POST("api/chats/{id}/messages")
    suspend fun sendMessage(
        @Path("id") id: String,
        @Header("Idempotency-Key") key: String,
        @Body body: SendMessageRequest
    ): Response<MessageResponse>
}
