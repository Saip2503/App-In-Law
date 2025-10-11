// You would create a new file: ChatViewModel.kt
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.legalaidchatbot.Message
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    val messages = MutableLiveData<List<Message>>()
    private val messageHistory = mutableListOf<Message>()

    // Your API call logic (routeAndAnswerQuery, etc.) would be moved here.
    fun sendMessage(query: String) {
        // Add user message
        messageHistory.add(Message(query, true))
        messages.value = messageHistory

        // Launch coroutine to get bot response
        viewModelScope.launch {
            // ... your API call logic ...
            // When you get a response:
            // val botResponse = ...
            // messageHistory.add(Message(botResponse, false))
            // messages.value = messageHistory
        }
    }
}