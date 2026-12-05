package com.reza.irspace.data.cache

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.reza.irspace.data.dto.ChatDto

class ChatCache(context: Context) {
    private val prefs = context.getSharedPreferences("irspace_chat_cache_v1", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val listType = object : TypeToken<List<ChatDto>>() {}.type

    fun getChats(): List<ChatDto> = runCatching { gson.fromJson<List<ChatDto>>(prefs.getString("chats", "[]"), listType) ?: emptyList() }.getOrDefault(emptyList())
    fun saveChats(chats: List<ChatDto>) { prefs.edit().putString("chats", gson.toJson(chats)).apply() }
    fun getChat(id: String): ChatDto? = runCatching { gson.fromJson(prefs.getString("chat_$id", null), ChatDto::class.java) }.getOrNull()
    fun saveChat(chat: ChatDto) {
        val id = chat.id ?: chat.chat_id ?: return
        prefs.edit().putString("chat_$id", gson.toJson(chat)).apply()
        val current = getChats().toMutableList()
        val idx = current.indexOfFirst { (it.id ?: it.chat_id) == id }
        if (idx >= 0) current[idx] = chat else current.add(0, chat)
        saveChats(current)
    }
    fun removeChat(id: String) {
        prefs.edit().remove("chat_$id").apply()
        saveChats(getChats().filterNot { (it.id ?: it.chat_id) == id })
    }
    fun clear() { prefs.edit().clear().apply() }
}
