package com.example.laundrygo.data.repository

import com.example.laundrygo.data.model.Review
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

class ReviewRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    /* ================= LISTEN SHOP REVIEWS (FOR OWNER & CUSTOMER) ================= */

    fun listenToShopReviews(
        shopId: String? = auth.currentUser?.uid,
        onUpdate: (List<Review>) -> Unit
    ): ListenerRegistration? {

        val targetShopId = shopId ?: auth.currentUser?.uid ?: return null

        return db.collection("shops")
            .document(targetShopId)
            .collection("reviews")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    error.printStackTrace()
                    onUpdate(emptyList())
                    return@addSnapshotListener
                }

                val reviews = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Review::class.java)?.copy(
                        id = doc.id
                    )
                } ?: emptyList()

                // Bagong review muna ang lalabas
                onUpdate(reviews.sortedByDescending { it.createdAt })
            }
    }

    /* ================= SUBMIT REVIEW (CUSTOMER SIDE) ================= */

    suspend fun submitReview(
        shopId: String,
        orderId: String,
        userName: String,
        userImage: String? = null,
        overallRating: Int,
        qualityRating: Int,
        deliveryRating: Int,
        reviewText: String
    ): Boolean {

        val userId = auth.currentUser?.uid ?: return false

        return try {

            /* ================= CHECK DOUBLE REVIEW ================= */

            val existingReview = db.collection("shops")
                .document(shopId)
                .collection("reviews")
                .whereEqualTo("orderId", orderId)
                .whereEqualTo("customerId", userId)
                .get()
                .await()

            if (!existingReview.isEmpty) {
                return false
            }

            val safeName = userName.trim().ifEmpty { "Customer" }

            val review = Review(
                orderId = orderId,
                shopId = shopId,
                customerId = userId,
                customerName = safeName,
                customerImage = userImage,
                overallRating = overallRating,
                qualityRating = qualityRating,
                deliveryRating = deliveryRating,
                reviewText = reviewText,
                createdAt = System.currentTimeMillis()
            )

            /* ================= SAVE REVIEW ================= */

            db.collection("shops")
                .document(shopId)
                .collection("reviews")
                .add(review)
                .await()

            /* ================= UPDATE SHOP RATING ================= */

            updateShopRating(shopId)

            /* ================= MARK ORDER AS RATED ================= */

            try {
                db.collection("orders")
                    .document(orderId)
                    .update("isRated", true)
                    .await()
            } catch (e: Exception) {
                /* If order already archived */
                try {
                    db.collection("archived_orders")
                        .document(orderId)
                        .update("isRated", true)
                        .await()
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /* ================= REPLY TO REVIEW (OWNER SIDE) ================= */

    suspend fun replyToReview(
        reviewId: String,
        replyText: String,
        ownerImageUrl: String? = null
    ): Boolean {

        val shopId = auth.currentUser?.uid ?: return false

        return try {

            val updates = mutableMapOf<String, Any>(
                "ownerReply" to replyText
            )

            if (!ownerImageUrl.isNullOrBlank()) {
                updates["ownerImage"] = ownerImageUrl
            }

            db.collection("shops")
                .document(shopId)
                .collection("reviews")
                .document(reviewId)
                .update(updates)
                .await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /* ================= UPDATE SHOP RATING ================= */

    private suspend fun updateShopRating(shopId: String) {

        try {

            val snapshot = db.collection("shops")
                .document(shopId)
                .collection("reviews")
                .get()
                .await()

            val reviews = snapshot.documents

            if (reviews.isEmpty()) return

            val totalReviews = reviews.size

            val averageRating = reviews.mapNotNull {
                it.getDouble("overallRating") ?: it.getLong("overallRating")?.toDouble()
            }.average()

            db.collection("shops")
                .document(shopId)
                .update(
                    mapOf(
                        "rating" to averageRating,
                        "totalReviews" to totalReviews
                    )
                )
                .await()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}