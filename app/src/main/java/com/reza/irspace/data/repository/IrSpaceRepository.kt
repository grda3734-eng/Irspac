package com.reza.irspace.data.repository

import android.content.Context
import com.google.gson.Gson
import com.reza.irspace.data.cache.ChatCache
import com.reza.irspace.data.dto.*
import com.reza.irspace.data.network.ApiService
import com.reza.irspace.data.session.SessionStore
import java.io.IOException
import java.util.UUID

class BackendApiException(
    val httpStatus: Int,
    val backendCode: String?,
    override val message: String,
    val retryAfterSeconds: Int? = null
) : IOException(message)

class IrSpaceRepository(
    private val api: ApiService,
    private val session: SessionStore,
    context: Context
) {
    private val cache = ChatCache(context.applicationContext)
    private val gson = Gson()

    private val accountPrefs = context.applicationContext.getSharedPreferences(
        "irspace_account_cache_v1", Context.MODE_PRIVATE
    )

    fun cachedAccount(): AccountEnvelope? = runCatching {
        gson.fromJson(accountPrefs.getString("snapshot", null), AccountEnvelope::class.java)
    }.getOrNull()

    fun shouldRefreshAccount(maxAgeMillis: Long = 15 * 60 * 1000L): Boolean {
        val cached = cachedAccount() ?: return true
        if (cached.account == null) return true
        val savedAt = accountPrefs.getLong("updated_at", 0L)
        return savedAt <= 0L || System.currentTimeMillis() - savedAt >= maxAgeMillis
    }

    fun cacheAccount(snapshot: AccountEnvelope) {
        accountPrefs.edit()
            .putString("snapshot", gson.toJson(snapshot))
            .putLong("updated_at", System.currentTimeMillis())
            .apply()
    }

    private fun clearAccountCache() {
        accountPrefs.edit().clear().apply()
    }

    private fun <T> requireBody(response: retrofit2.Response<T>): T {
        if (!response.isSuccessful) {
            val raw = runCatching { response.errorBody()?.string() }.getOrNull()
            val parsed = runCatching { gson.fromJson(raw, BackendError::class.java) }.getOrNull()
            throw BackendApiException(
                response.code(), parsed?.error ?: parsed?.code,
                parsed?.message ?: "خطای سرور (HTTP ${response.code()})",
                parsed?.retryAfterSeconds ?: response.headers()["Retry-After"]?.toIntOrNull()
            )
        }
        return response.body() ?: throw IOException("پاسخ سرور خالی بود.")
    }

    suspend fun login(email: String, password: String): Result<AuthResponse> = runCatching {
        val body = requireBody(api.login(AuthRequest(email, password)))
        val token = body.accessToken?.takeIf { it.isNotBlank() } ?: throw IOException("توکن ورود از سرور دریافت نشد.")
        session.save(token)
        body.account?.let { cacheAccount(AccountEnvelope(account = it)) }
        body
    }

    suspend fun register(email: String, password: String): Result<AuthResponse> = runCatching {
        val body = requireBody(api.register(AuthRequest(email, password)))
        val token = body.accessToken?.takeIf { it.isNotBlank() }
            ?: throw IOException("ثبت‌نام انجام شد اما نشست خودکار از سرور دریافت نشد.")
        session.save(token)
        body.account?.let { cacheAccount(AccountEnvelope(account = it)) }
        body
    }

    suspend fun logout(): Result<Unit> = runCatching {
        // Local session is cleared even if the network request fails.
        try { api.logout() } finally { session.clear(); cache.clear(); clearAccountCache() }
    }

    suspend fun deleteAccount(): Result<Unit> = runCatching {
        requireBody(api.deleteAccount())
        session.clear()
        cache.clear()
        clearAccountCache()
    }

    suspend fun account(): Result<AccountEnvelope> = runCatching {
        requireBody(api.account()).also { cacheAccount(it) }
    }

    suspend fun usage(): Result<UsageDto> = runCatching {
        val env = requireBody(api.usage())
        env.usage ?: UsageDto(
            messagesUsed = env.legacyMessagesUsed,
            dailyMessageLimit = env.legacyMessagesLimit,
            imagesUsed = env.legacyImagesUsed,
            dailyImageLimit = env.legacyImagesLimit,
            chatsLimit = env.chatsLimit
        )
    }

    suspend fun chats(): Result<List<ChatDto>> = runCatching {
        val result = requireBody(api.chats()).chats.orEmpty()
        cache.saveChats(result)
        result
    }
    fun cachedChats(): List<ChatDto> = cache.getChats()
    fun cachedChat(id: String): ChatDto? = cache.getChat(id)
    fun cacheChat(chat: ChatDto) = cache.saveChat(chat)

    suspend fun createChat(title: String = "گفتگوی جدید"): Result<ChatDto> = runCatching {
        val env = requireBody(api.createChat(CreateChatRequest(title)))
        val chat = env.chat ?: ChatDto(
            id = env.id, chat_id = env.chat_id, title = env.title,
            created_at = env.created_at, updated_at = env.updated_at
        )
        if (chat.stableId().isNullOrBlank()) throw IOException("شناسه گفتگو در پاسخ سرور وجود ندارد.")
        cache.saveChat(chat)
        chat
    }

    suspend fun getChat(id: String): Result<ChatDto> = runCatching {
        val env = requireBody(api.chat(id))
        val base = env.chat ?: ChatDto(
            id = env.id, chat_id = env.chat_id, title = env.title,
            created_at = env.created_at, updated_at = env.updated_at
        )
        val chat = base.copy(messages = env.messages ?: base.messages.orEmpty())
        cache.saveChat(chat)
        chat
    }

    suspend fun deleteChat(id: String): Result<Unit> = runCatching {
        requireBody(api.deleteChat(id))
        cache.removeChat(id)
    }

    suspend fun send(id: String, text: String): Result<MessageResponse> = runCatching {
        requireBody(api.sendMessage(id, UUID.randomUUID().toString(), SendMessageRequest(message = text, type = "text")))
    }
}
