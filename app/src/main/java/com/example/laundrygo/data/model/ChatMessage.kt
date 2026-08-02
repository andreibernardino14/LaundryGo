package com.example.laundrygo.data.model

import com.google.firebase.Timestamp

data class ChatMessage(

    val messageId: String = "",

    val senderId: String = "",
    val receiverId: String = "",

    val text: String = "",

    val timestamp: Timestamp? = null,

    val isRead: Boolean = false
)