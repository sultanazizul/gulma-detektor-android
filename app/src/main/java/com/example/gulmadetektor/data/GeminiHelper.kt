package com.example.gulmadetektor.data

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: String = ""
)

class GeminiHelper(apiKey: String) {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-3-flash-preview",
        apiKey = apiKey
    )

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                "Halo! Saya Asisten WeedGuard. Kirim foto gulma atau tanya cara membasminya. Saya siap membantu kebun Anda tetap bersih!",
                false
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val chat = generativeModel.startChat(
        history = listOf(
            content(role = "user") { text("Anda adalah asisten AI ahli pertanian bernama WeedGuard. Tugas Anda adalah membantu petani di Indonesia mengidentifikasi gulma, memberikan saran pembasmian (herbisida dan organik), dan tips perawatan tanaman. Jawablah selalu dalam Bahasa Indonesia yang ramah dan mudah dipahami petani.") },
            content(role = "model") { text("Mengerti. Saya adalah WeedGuard, asisten ahli pertanian untuk petani Indonesia. Saya siap membantu identifikasi gulma dan solusinya.") }
        )
    )

    suspend fun sendMessage(prompt: String) {
        if (prompt.isBlank()) return

        // Add user message immediately
        val currentMessages = _messages.value.toMutableList()
        currentMessages.add(ChatMessage(prompt, true))
        _messages.value = currentMessages

        _isLoading.value = true

        try {
            val response = chat.sendMessage(prompt)
            val responseText = response.text ?: "Maaf, saya tidak mengerti."
            
            // Add bot response
            val updatedMessages = _messages.value.toMutableList()
            updatedMessages.add(ChatMessage(responseText, false))
            _messages.value = updatedMessages
        } catch (e: Exception) {
            val updatedMessages = _messages.value.toMutableList()
            updatedMessages.add(ChatMessage("Error: ${e.message}", false))
            _messages.value = updatedMessages
        } finally {
            _isLoading.value = false
        }
    }
}
