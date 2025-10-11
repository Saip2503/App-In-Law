package com.example.legalaidchatbot

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SharedPreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("LegalAidPrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveChatHistory(messages: List<Message>) {
        val json = gson.toJson(messages)
        prefs.edit().putString("chat_history_key", json).apply()
    }

    fun getChatHistory(): List<Message> {
        val json = prefs.getString("chat_history_key", null) ?: return emptyList()
        val type = object : TypeToken<List<Message>>() {}.type
        return gson.fromJson(json, type)
    }

    fun clearAllData() {
        prefs.edit().clear().apply()
    }
}