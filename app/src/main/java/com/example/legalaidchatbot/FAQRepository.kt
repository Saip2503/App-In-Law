package com.example.legalaidchatbot

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.IOException

// The FaqItem data class has been moved to its own file (FaqItem.kt)
// and will be imported automatically when used.

class FAQRepository(private val context: Context) {
    private val gson = Gson()

    fun loadFaqData(): List<FaqItem> {
        val jsonString: String
        try {
            // Read the JSON file from the assets folder
            jsonString = context.assets.open("faq.json").bufferedReader().use { it.readText() }
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            // Return an error list or log the failure
            return listOf(FaqItem("Error loading FAQ", "Could not load help data from local file."))
        }

        val listFaqType = object : TypeToken<List<FaqItem>>() {}.type
        return gson.fromJson(jsonString, listFaqType)
    }
}
