package com.example.laundrygo.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.laundrygo.data.model.NotificationItem
import com.example.laundrygo.data.repository.NotificationRepository

class NotificationViewModel : ViewModel() {

    private val repository = NotificationRepository()

    var notifications = mutableStateOf<List<NotificationItem>>(emptyList())
        private set

    fun loadNotifications(userId: String) {
        repository.listenToNotifications(userId) {
            notifications.value = it
        }
    }

    fun markAsRead(id: String) {
        repository.markAsRead(id)
    }
}