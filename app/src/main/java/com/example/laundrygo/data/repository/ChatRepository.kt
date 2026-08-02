package com.example.laundrygo.data.repository

import com.example.laundrygo.data.model.ChatConversation
import com.example.laundrygo.data.model.ChatMessage
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions

class ChatRepository {

    private val db = FirebaseFirestore.getInstance()
    private val notificationRepository = NotificationRepository()

    /* ================= GENERATE CONVERSATION ID ================= */

    private fun generateConversationId(
        customerId: String,
        ownerId: String
    ): String {

        return if (customerId < ownerId)
            "${customerId}_${ownerId}"
        else
            "${ownerId}_${customerId}"
    }

    /* ================= SEND MESSAGE ================= */

    fun sendMessage(
        customerId: String,
        ownerId: String,
        senderId: String,
        messageText: String
    ) {

        if (customerId.isBlank() || ownerId.isBlank()) return
        if (messageText.isBlank()) return

        val conversationId = generateConversationId(customerId, ownerId)

        val conversationRef =
            db.collection("conversations")
                .document(conversationId)

        val messageRef =
            conversationRef
                .collection("messages")
                .document()

        val receiverId =
            if (senderId == customerId) ownerId else customerId

        val now = Timestamp.now()

        /* ================= CREATE MESSAGE ================= */

        val message = ChatMessage(
            messageId = messageRef.id,
            senderId = senderId,
            receiverId = receiverId,
            text = messageText,
            timestamp = now,
            isRead = false
        )

        messageRef.set(message)

        /* ================= LOAD CUSTOMER INFO ================= */

        db.collection("users")
            .document(customerId)
            .get()
            .addOnSuccessListener { userDoc ->

                val customerName =
                    userDoc.getString("fullName") ?: "Customer"

                val customerProfile =
                    userDoc.getString("profileImageUrl") ?: ""

                /* ================= LOAD SHOP INFO ================= */

                db.collection("shops")
                    .document(ownerId)
                    .get()
                    .addOnSuccessListener { shopDoc ->

                        val shopName =
                            shopDoc.getString("shopName") ?: "Laundry Shop"

                        val shopProfile =
                            shopDoc.getString("profileImageUrl") ?: ""

                        /* ================= CREATE / UPDATE CONVERSATION ================= */

                        val conversation = hashMapOf(

                            "conversationId" to conversationId,

                            "customerId" to customerId,
                            "customerName" to customerName,
                            "customerProfile" to customerProfile,

                            "ownerId" to ownerId,
                            "shopName" to shopName,
                            "shopProfile" to shopProfile,

                            "lastMessage" to messageText,
                            "lastMessageTimestamp" to now,
                            "lastSenderId" to senderId
                        )

                        conversationRef.set(
                            conversation,
                            SetOptions.merge()
                        )

                        /* ================= UPDATE UNREAD COUNTERS ================= */

                        if (senderId == ownerId) {

                            conversationRef.update(
                                "unreadCustomer",
                                FieldValue.increment(1)
                            )

                        } else {

                            conversationRef.update(
                                "unreadOwner",
                                FieldValue.increment(1)
                            )
                        }

                        /* ================= SEND NOTIFICATION ================= */

                        notificationRepository.sendNotification(
                            userId = receiverId,
                            title = shopName,
                            message = messageText,
                            type = "MESSAGE",
                            relatedId = conversationId
                        )
                    }
            }
    }

    /* ================= LISTEN TO MESSAGES ================= */

    fun listenToMessages(
        conversationId: String,
        onUpdate: (List<ChatMessage>) -> Unit
    ) {

        if (conversationId.isBlank()) return

        db.collection("conversations")
            .document(conversationId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->

                if (snapshot != null) {

                    val messages =
                        snapshot.documents.mapNotNull {
                            it.toObject(ChatMessage::class.java)
                        }

                    onUpdate(messages)
                }
            }
    }

    /* ================= LISTEN TO CHAT LIST ================= */

    fun listenToChats(
        userId: String,
        isCustomer: Boolean,
        onUpdate: (List<ChatConversation>) -> Unit
    ) {

        if (userId.isBlank()) return

        val query =
            if (isCustomer) {

                db.collection("conversations")
                    .whereEqualTo("customerId", userId)

            } else {

                db.collection("conversations")
                    .whereEqualTo("ownerId", userId)
            }

        query
            .orderBy("lastMessageTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->

                if (snapshot != null) {

                    val chats =
                        snapshot.documents.mapNotNull {
                            it.toObject(ChatConversation::class.java)
                        }

                    onUpdate(chats)
                }
            }
    }

    /* ================= MARK AS READ ================= */

    fun markConversationAsRead(
        conversationId: String,
        isCustomer: Boolean
    ) {

        if (conversationId.isBlank()) return

        val field =
            if (isCustomer)
                "unreadCustomer"
            else
                "unreadOwner"

        db.collection("conversations")
            .document(conversationId)
            .update(field, 0)
    }
}