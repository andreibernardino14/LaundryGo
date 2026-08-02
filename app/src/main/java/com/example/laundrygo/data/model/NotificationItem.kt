package com.example.laundrygo.data.model

import com.google.firebase.Timestamp

data class NotificationItem(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "",
    val relatedId: String = "",
    val timestamp: Timestamp? = null,
    val isRead: Boolean = false
)