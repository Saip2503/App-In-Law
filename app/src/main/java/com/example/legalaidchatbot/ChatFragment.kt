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

    private lateinit var prefsManager: SharedPreferencesManager
    private lateinit var faqRepository: FAQRepository
    private lateinit var faqData: List<FaqItem>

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

    private val legalAidUrl = "https://sp2503-ai-legalaid-chatbot-server.hf.space/get-solution"
    private val murilNonEnglishUrl = "https://sp2503-muril-model.hf.space/get-answer"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefsManager = SharedPreferencesManager(requireContext())
        faqRepository = FAQRepository(requireContext())

        messages.addAll(prefsManager.getChatHistory())
        faqData = faqRepository.loadFaqData()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chat, container, false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        prefsManager.saveChatHistory(messages)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        toolbar = view.findViewById(R.id.toolbar)
        chatRecyclerView = view.findViewById(R.id.chat_recycler_view)
        messageEditText = view.findViewById(R.id.message_edit_text)
        sendButton = view.findViewById(R.id.send_button)
        sosFab = view.findViewById(R.id.sos_fab)

        (requireActivity() as AppCompatActivity).setSupportActionBar(toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        chatAdapter = ChatAdapter(messages)
        chatRecyclerView.adapter = chatAdapter
        chatRecyclerView.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }

        if (messages.isEmpty()) {
            addMessage(Message("Hello! I am your legal aid chatbot. Ask in English or other regional languages.", false))
        }

        sendButton.setOnClickListener {
            val query = messageEditText.text.toString().trim()
            if (query.isNotEmpty()) {
                addMessage(Message(query, true))
                messageEditText.text.clear()
                // Add a "typing" indicator for immediate user feedback
                addMessage(Message("🤖 Typing...", false))
                routeAndAnswerQuery(query)
            }
        }

        sosFab.setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = android.net.Uri.parse("tel:112")
            }
            startActivity(intent)
        }
    }

    private fun addMessage(message: Message) {
        messages.add(message)
        if (::chatAdapter.isInitialized) {
            chatAdapter.notifyItemInserted(messages.size - 1)
            chatRecyclerView.scrollToPosition(messages.size - 1)
        }
    }

    /**
     * Helper function to remove the "Typing..." indicator before showing the real response.
     */
    private fun removeTypingIndicator() {
        if (messages.isNotEmpty() && messages.last().text == "🤖 Typing...") {
            val lastIndex = messages.size - 1
            messages.removeAt(lastIndex)
            if (::chatAdapter.isInitialized) {
                chatAdapter.notifyItemRemoved(lastIndex)
            }
        }
    }

    private fun checkFaqResponse(query: String): String? {
        val normalizedQuery = query.lowercase()
        if (normalizedQuery.split(" ").size < 3) return null

        return faqData.find {
            it.question.lowercase().contains(normalizedQuery) || normalizedQuery.contains(it.question.lowercase().split("?").first())
        }?.answer
    }

    private fun routeAndAnswerQuery(query: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val faqAnswer = checkFaqResponse(query)
            if (faqAnswer != null) {
                withContext(Dispatchers.Main) {
                    removeTypingIndicator() // Remove "Typing..."
                    addMessage(Message("🤖 (FAQ): $faqAnswer", false))
                }
                return@launch
            }

            val isEnglish = isLikelyEnglish(query)
            val (targetUrl, langCode, modelName) = if (isEnglish) {
                Triple(legalAidUrl, null, "English Legal Aid")
            } else {
                withContext(Dispatchers.Main) {
                    removeTypingIndicator() // Remove "Typing..."
                    addMessage(Message("...Routing non-English query to MURIL Multilingual.", false))
                }
                Triple(murilNonEnglishUrl, "hi", "MURIL Multilingual")
            }

            getAnswerFromTarget(query, targetUrl, langCode, modelName)
        }
    }

    private fun isLikelyEnglish(query: String): Boolean {
        val nonEnglishPattern = Regex("[\\u0900-\\u097F]")
        return !query.contains(nonEnglishPattern)
    }

    private suspend fun getAnswerFromTarget(query: String, url: String, langCode: String?, modelName: String) {
        val payloadMap = mutableMapOf("question" to query)
        langCode?.let { payloadMap["lang"] = it }

        val json = gson.toJson(payloadMap)
        val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder().url(url).post(body).build()

        try {
            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string()
                withContext(Dispatchers.Main) {
                    removeTypingIndicator() // Always remove indicator before adding final message
                    if (response.isSuccessful && responseBody != null) {
                        try {
                            val parsedResponse = gson.fromJson(responseBody, Map::class.java)
                            val solution = parsedResponse["solution"] as? String ?: parsedResponse["answer"] as? String
                            if (solution != null) {
                                addMessage(Message(solution, false))
                            } else {
                                addMessage(Message("Error: No answer key found in $modelName response.", false))
                            }
                        } catch (e: Exception) {
                            addMessage(Message("Error parsing $modelName response: ${e.message}", false))
                        }
                    } else {
                        addMessage(Message("Error: Server returned code ${response.code} from $modelName.", false))
                    }
                }
            }
        } catch (e: IOException) {
            withContext(Dispatchers.Main) {
                removeTypingIndicator() // Also remove on network failure
                addMessage(Message("Error: Failed to connect to $modelName server ($url).", false))
            }
        }
    }
}