package com.example.laundrygo.data.repository

import android.util.Log
import com.example.laundrygo.data.model.Shop
import com.example.laundrygo.data.model.Service
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class ShopRepository {

    private val db = FirebaseFirestore.getInstance()

    fun listenApprovedShops(
        onUpdate: (List<Shop>) -> Unit
    ): ListenerRegistration {
        return db.collection("shops")
            .whereEqualTo("verificationStatus", "approved")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("SHOP_LISTENER_ERROR", error.message ?: "")
                    onUpdate(emptyList())
                    return@addSnapshotListener
                }

                val shops = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Shop::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                onUpdate(shops)
            }
    }

    fun listenShopById(
        shopId: String,
        onUpdate: (Shop?) -> Unit
    ): ListenerRegistration {
        return db.collection("shops")
            .document(shopId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("SHOP_SINGLE_ERROR", error.message ?: "")
                    onUpdate(null)
                    return@addSnapshotListener
                }

                if (snapshot == null || !snapshot.exists()) {
                    onUpdate(null)
                    return@addSnapshotListener
                }

                val shop = snapshot.toObject(Shop::class.java)?.copy(
                    id = snapshot.id
                )

                onUpdate(shop)
            }
    }

    suspend fun getShopById(shopId: String): Shop? {
        return try {
            val snapshot = db.collection("shops")
                .document(shopId)
                .get()
                .await()

            if (!snapshot.exists()) return null

            snapshot.toObject(Shop::class.java)?.copy(
                id = snapshot.id
            )
        } catch (e: Exception) {
            Log.e("GET_SHOP_ERROR", e.message ?: "")
            null
        }
    }

    fun createShop(
        ownerId: String,
        shopName: String,
        address: String,
        onComplete: () -> Unit
    ) {
        val shop = Shop(
            id = ownerId,
            ownerId = ownerId,
            shopName = shopName,
            address = address,
            verificationStatus = "pending",
            rating = 0.0,
            totalReviews = 0,
            profileImageUrl = "",
            coverImageUrl = "",
            createdAt = Timestamp.now()
        )

        db.collection("shops")
            .document(ownerId)
            .set(shop)
            .addOnSuccessListener { onComplete() }
            .addOnFailureListener {
                Log.e("CREATE_SHOP_ERROR", it.message ?: "")
                onComplete()
            }
    }

    fun updateShop(
        shop: Shop,
        onComplete: () -> Unit
    ) {
        db.collection("shops")
            .document(shop.id)
            .set(shop, SetOptions.merge())
            .addOnSuccessListener { onComplete() }
            .addOnFailureListener {
                Log.e("UPDATE_SHOP_ERROR", it.message ?: "")
                onComplete()
            }
    }

    suspend fun updateShopRating(
        shopId: String,
        newRating: Double
    ) {
        try {
            val shopRef = db.collection("shops").document(shopId)
            val snapshot = shopRef.get().await()

            val currentTotal = snapshot.getLong("totalReviews") ?: 0L
            val currentRating = snapshot.getDouble("rating") ?: 0.0

            val newTotal = currentTotal + 1
            val updatedRating = ((currentRating * currentTotal) + newRating) / newTotal

            shopRef.update(
                mapOf(
                    "rating" to updatedRating,
                    "totalReviews" to newTotal
                )
            ).await()
        } catch (e: Exception) {
            Log.e("UPDATE_RATING_ERROR", e.message ?: "")
        }
    }

    fun addService(
        shopId: String,
        service: Service,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("shops")
            .document(shopId)
            .collection("services")
            .add(service)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun listenActiveServices(
        shopId: String,
        onUpdate: (List<Service>) -> Unit
    ): ListenerRegistration {
        return db.collection("shops")
            .document(shopId)
            .collection("services")
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("SERVICE_LISTENER_ERROR", error.message ?: "")
                    onUpdate(emptyList())
                    return@addSnapshotListener
                }

                val services = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Service::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                onUpdate(services)
            }
    }

    fun deactivateService(
        shopId: String,
        serviceId: String
    ) {
        db.collection("shops")
            .document(shopId)
            .collection("services")
            .document(serviceId)
            .update("isActive", false)
    }
}