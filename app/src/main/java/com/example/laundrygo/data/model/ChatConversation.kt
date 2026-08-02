package com.example.laundrygo.data.model

import com.google.firebase.Timestamp

data class ChatConversation(

    val conversationId: String = "",

    val customerId: String = "",
    val ownerId: String = "",

    val customerName: String = "",
    val customerProfile: String = "",

    val shopName: String = "",
    val shopProfile: String = "",

    val lastMessage: String = "",

    val lastMessageTimestamp: Timestamp? = null,

    val lastSenderId: String = "",

    val unreadCustomer: Int = 0,
    val unreadOwner: Int = 0
)