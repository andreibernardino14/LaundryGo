package com.example.laundrygo.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.laundrygo.data.model.ChatConversation
import com.example.laundrygo.data.model.ChatMessage
import com.example.laundrygo.data.repository.ChatRepository

class ChatViewModel : ViewModel() {

    private val repository = ChatRepository()

    var chatList = mutableStateOf<List<ChatConversation>>(emptyList())
        private set

    var messages = mutableStateOf<List<ChatMessage>>(emptyList())
        private set

    fun loadChats(userId: String, isCustomer: Boolean) {

        repository.listenToChats(userId, isCustomer) {
            chatList.value = it
        }
    }

    fun loadMessages(conversationId: String) {

        repository.listenToMessages(conversationId) {
            messages.value = it
        }
    }

    fun sendMessage(
        customerId: String,
        ownerId: String,
        senderId: String,
        text: String
    ) {

        repository.sendMessage(
            customerId,
            ownerId,
            senderId,
            text
        )
    }
}