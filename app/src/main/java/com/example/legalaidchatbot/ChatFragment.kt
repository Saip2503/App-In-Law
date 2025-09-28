package com.example.legalaidchatbot

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import java.io.IOException

class ChatFragment : Fragment() {

    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var messageEditText: EditText
    private lateinit var sendButton: ImageButton
    private lateinit var sosFab: FloatingActionButton
    private lateinit var toolbar: Toolbar

    private lateinit var chatAdapter: ChatAdapter
    private val messages = mutableListOf<Message>()

    private val client: OkHttpClient
    init {
        val logging = HttpLoggingInterceptor().apply {
            setLevel(HttpLoggingInterceptor.Level.BODY)
        }
        client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    private val gson = Gson()
    private val apiBaseUrl = "https://sp2503-ai-legalaid-chatbot-server.hf.space"
    private val apiEndpoint = "/get-solution"
    private val fullUrl = "$apiBaseUrl$apiEndpoint"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        toolbar = view.findViewById(R.id.toolbar)
        chatRecyclerView = view.findViewById(R.id.chat_recycler_view)
        messageEditText = view.findViewById(R.id.message_edit_text)
        sendButton = view.findViewById(R.id.send_button)
        sosFab = view.findViewById(R.id.sos_fab)

        // Toolbar setup
        (requireActivity() as AppCompatActivity).setSupportActionBar(toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayShowHomeEnabled(true)
        // It's good practice to set this if the fragment will handle menu items, though not strictly needed for just a back arrow
        // setHasOptionsMenu(true) 
        toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        chatAdapter = ChatAdapter(messages)
        chatRecyclerView.adapter = chatAdapter
        chatRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Initial welcome message from the bot
        if (messages.isEmpty()) { // Add welcome message only if not already present (e.g. on config change)
            addMessage(Message("Hello! I am your legal aid chatbot. I can provide general legal information for women's safety. How can I help you?", false))
        }

        sendButton.setOnClickListener {
            val query = messageEditText.text.toString().trim()
            if (query.isNotEmpty()) {
                addMessage(Message(query, true))
                messageEditText.text.clear()
                getChatbotResponse(query)
            }
        }

        sosFab.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = android.net.Uri.parse("tel:112") // Emergency number
            }
            startActivity(intent)
        }
    }

    private fun addMessage(message: Message) {
        messages.add(message)
        if (::chatAdapter.isInitialized) { // Ensure adapter is initialized
            chatAdapter.notifyItemInserted(messages.size - 1)
            chatRecyclerView.scrollToPosition(messages.size - 1)
        }
    }

    private fun getChatbotResponse(query: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val json = gson.toJson(mapOf("question" to query))
            val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder().url(fullUrl).post(body).build()

            try {
                client.newCall(request).execute().use { response ->
                    val responseBody = response.body?.string()
                    withContext(Dispatchers.Main) {
                        if (response.isSuccessful && responseBody != null) {
                            try {
                                val parsedResponse = gson.fromJson(responseBody, Map::class.java)
                                val solution = parsedResponse["solution"] as String?
                                if (solution != null) {
                                    addMessage(Message(solution, false))
                                } else {
                                    addMessage(Message("Error: No solution found in the server response.", false))
                                }
                            } catch (e: Exception) {
                                addMessage(Message("Error parsing server response: ${e.message}", false))
                            }
                        } else {
                            addMessage(Message("Error: Server returned code ${response.code}", false))
                        }
                    }
                }
            } catch (e: IOException) {
                withContext(Dispatchers.Main) {
                    addMessage(Message("Error: Failed to connect to the server. Check your network or server status.", false))
                }
            }
        }
    }
}