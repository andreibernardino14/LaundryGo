package com.example.laundrygo.data.repository

import com.example.laundrygo.data.model.NotificationItem
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class NotificationRepository {

    private val db = FirebaseFirestore.getInstance()

    fun sendNotification(
        userId: String,
        title: String,
        message: String,
        type: String,
        relatedId: String
    ) {
        val ref = db.collection("notifications").document()

        val data = hashMapOf(
            "id" to ref.id,
            "userId" to userId,
            "title" to title,
            "message" to message,
            "type" to type,
            "relatedId" to relatedId,
            "timestamp" to FieldValue.serverTimestamp(),
            "isRead" to false
        )

        ref.set(data)
    }

    fun listenToNotifications(
        userId: String,
        onUpdate: (List<NotificationItem>) -> Unit
    ) {
        db.collection("notifications")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->

                val list = snapshot?.toObjects(NotificationItem::class.java)
                if (list != null) onUpdate(list)
            }
    }

    fun markAsRead(notificationId: String) {
        db.collection("notifications")
            .document(notificationId)
            .update("isRead", true)
    }
}