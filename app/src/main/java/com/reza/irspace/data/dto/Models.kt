package com.reza.irspace.data.dto

import com.google.gson.annotations.SerializedName

data class AuthRequest(val email: String, val password: String)
data class AuthResponse(
    val success: Boolean? = null,
    val account: AccountDto? = null,
    @SerializedName(value = "accessToken", alternate = ["token", "access_token"])
    val accessToken: String? = null,
    val tokenType: String? = null,
    val expiresIn: Long? = null,
    val message: String? = null,
    val error: String? = null
)
data class GenericResponse(val success: Boolean? = null, val message: String? = null, val error: String? = null)
data class BackendError(
    val success: Boolean? = null,
    val error: String? = null,
    val code: String? = null,
    val message: String? = null,
    val retryAfterSeconds: Int? = null
)
data class HealthDto(val success: Boolean? = null, val status: String? = null, val service: String? = null, val time: String? = null)
data class AccountDto(
    val id: String? = null,
    val email: String? = null,
    @SerializedName(value = "createdAt", alternate = ["created_at"])
    val createdAt: String? = null
)
data class UsageDto(
    val date: String? = null,
    @SerializedName(value = "messagesUsed", alternate = ["messages_used"])
    val messagesUsed: Int? = null,
    @SerializedName(value = "messagesRemaining")
    val messagesRemaining: Int? = null,
    @SerializedName(value = "dailyMessageLimit", alternate = ["messages_limit"])
    val dailyMessageLimit: Int? = null,
    @SerializedName(value = "imagesUsed", alternate = ["images_used"])
    val imagesUsed: Int? = null,
    @SerializedName(value = "imagesRemaining")
    val imagesRemaining: Int? = null,
    @SerializedName(value = "dailyImageLimit", alternate = ["images_limit"])
    val dailyImageLimit: Int? = null,
    @SerializedName(value = "chats_limit")
    val chatsLimit: Int? = null
)
data class AccountEnvelope(val success: Boolean? = null, val account: AccountDto? = null, val usage: UsageDto? = null)
data class UsageEnvelope(
    val success: Boolean? = null, val usage: UsageDto? = null,
    @SerializedName("messages_used") val legacyMessagesUsed: Int? = null,
    @SerializedName("messages_limit") val legacyMessagesLimit: Int? = null,
    @SerializedName("images_used") val legacyImagesUsed: Int? = null,
    @SerializedName("images_limit") val legacyImagesLimit: Int? = null,
    @SerializedName("chats_limit") val chatsLimit: Int? = null
) {
    // Compatibility accessors for the existing HomeViewModel.
    val messages_used: Int? get() = usage?.messagesUsed ?: legacyMessagesUsed
    val messages_limit: Int? get() = usage?.dailyMessageLimit ?: legacyMessagesLimit
    val images_used: Int? get() = usage?.imagesUsed ?: legacyImagesUsed
    val images_limit: Int? get() = usage?.dailyImageLimit ?: legacyImagesLimit
}
data class ChatsResponse(val success: Boolean? = null, val chats: List<ChatDto>? = null)
data class CreateChatRequest(val title: String = "گفتگوی جدید")
data class ChatEnvelope(
    val success: Boolean? = null, val chat: ChatDto? = null, val messages: List<MessageDto>? = null,
    val id: String? = null, val chat_id: String? = null, val title: String? = null,
    val created_at: String? = null, val updated_at: String? = null
)
data class ChatDto(
    val id: String? = null, val chat_id: String? = null, val title: String? = null,
    val created_at: String? = null, val updated_at: String? = null,
    val last_message: String? = null, val messages: List<MessageDto>? = null
) {
    fun stableId(): String? = id ?: chat_id
}
data class SendMessageRequest(val message: String, val type: String = "text")
data class MessageResponse(
    val success: Boolean? = null, val reply: String? = null, val response: String? = null,
    val content: String? = null, val userMessage: MessageDto? = null,
    val assistantMessage: MessageDto? = null, val usage: UsageDto? = null,
    // Legacy optional property retained for the current UI call site.
    val message: MessageDto? = null,
    val error: String? = null, val details: String? = null
)
data class MessageDto(
    val id: String? = null, val role: String? = null, val content: String? = null,
    val message: String? = null, val created_at: String? = null
)
