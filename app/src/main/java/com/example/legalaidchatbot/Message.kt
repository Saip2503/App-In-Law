package com.example.legalaidchatbot

// Data class to represent a single chat message.
// `text` is the message content.
// `isUserMessage` is a boolean to distinguish between user messages (true)
// and chatbot responses (false).
data class Message(
    val text: String,
    val isUserMessage: Boolean
)
