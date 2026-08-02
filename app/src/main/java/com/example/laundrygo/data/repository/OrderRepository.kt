package com.example.laundrygo.data.repository

import android.util.Log
import com.example.laundrygo.data.model.Order
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await
import kotlin.math.ceil

class OrderRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    /* ================= OWNER ACTIVE ORDERS ================= */

    fun listenToOrders(
        ownerId: String,
        onUpdate: (List<Order>) -> Unit
    ): ListenerRegistration {

        return db.collection("orders")
            .whereEqualTo("ownerId", ownerId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    Log.e("ORDER_LISTENER", error.message ?: "")
                    onUpdate(emptyList())
                    return@addSnapshotListener
                }

                val orders = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Order::class.java)?.copy(orderId = doc.id)
                }.orEmpty()

                onUpdate(orders.sortedByDescending { it.createdAt })
            }
    }

    /* ================= ARCHIVED ORDERS ================= */

    fun listenArchivedOrders(
        ownerId: String,
        onUpdate: (List<Order>) -> Unit
    ): ListenerRegistration {

        return db.collection("archived_orders")
            .whereEqualTo("ownerId", ownerId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onUpdate(emptyList())
                    return@addSnapshotListener
                }

                val orders = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Order::class.java)?.copy(orderId = doc.id)
                }.orEmpty()

                onUpdate(
                    orders.sortedByDescending {
                        it.completedAt ?: it.createdAt
                    }
                )
            }
    }

    /* ================= CUSTOMER ORDERS ================= */

    fun listenToCustomerOrders(
        onUpdate: (List<Order>) -> Unit
    ): ListenerRegistration {

        val customerId = auth.currentUser?.uid ?: ""

        return db.collection("orders")
            .whereEqualTo("customerId", customerId)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onUpdate(emptyList())
                    return@addSnapshotListener
                }

                val orders = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Order::class.java)?.copy(orderId = doc.id)
                }.orEmpty()

                onUpdate(orders.sortedByDescending { it.createdAt })
            }
    }

    /* ================= CREATE ORDER ================= */

    suspend fun createOrder(order: Order): Boolean {

        return try {

            val userId = auth.currentUser?.uid ?: return false

            val userDoc = db.collection("users")
                .document(userId)
                .get()
                .await()

            val customerName = userDoc.getString("fullName") ?: ""

            val docRef = db.collection("orders").document()

            val orderWithId = order.copy(
                orderId = docRef.id,
                customerName = customerName,
                createdAt = System.currentTimeMillis()
            )

            docRef.set(orderWithId).await()

            true

        } catch (e: Exception) {

            Log.e("CREATE_ORDER_ERROR", e.message ?: "")
            false
        }
    }

    /* ================= UPDATE FINAL WEIGHT & PRICE WITH DISCOUNT ================= */

    suspend fun updateFinalWeight(
        orderId: String,
        finalKilo: Double,
        pricePerLoad: Double,
        discount: Double = 0.0,
        finalPrice: Double = 0.0
    ): Boolean {

        return try {

            val loads = ceil(finalKilo / 8).toInt()

            // Calculate price if finalPrice wasn't passed directly
            val computedPrice = if (finalPrice > 0.0) {
                finalPrice
            } else {
                val rawTotal = loads * pricePerLoad
                if (rawTotal - discount > 0) rawTotal - discount else 0.0
            }

            val updates = mapOf(
                "finalKilo" to finalKilo,
                "finalLoads" to loads,
                "discountAmount" to discount,
                "finalPrice" to computedPrice,
                "status" to "Weighed"
            )

            db.collection("orders")
                .document(orderId)
                .update(updates)
                .await()

            true

        } catch (e: Exception) {
            Log.e("UPDATE_WEIGHT_ERROR", e.message ?: "")
            false
        }
    }

    /* ================= UPDATE STATUS ================= */

    suspend fun updateOrderStatus(
        orderId: String,
        newStatus: String
    ): Boolean {

        return try {

            val updates = mutableMapOf<String, Any>(
                "status" to newStatus
            )

            if (newStatus == "Completed") {
                updates["completedAt"] = System.currentTimeMillis()
            }

            db.collection("orders")
                .document(orderId)
                .update(updates)
                .await()

            true

        } catch (e: Exception) {
            false
        }
    }

    /* ================= ARCHIVE AFTER RATING ================= */

    suspend fun archiveAfterRating(orderId: String): Boolean {

        return try {

            val orderRef = db.collection("orders").document(orderId)

            val doc = orderRef.get().await()

            val order = doc.toObject(Order::class.java)
                ?.copy(orderId = doc.id)
                ?: return false

            /* SAVE ANALYTICS */

            db.collection("sales_analytics")
                .document(orderId)
                .set(
                    mapOf(
                        "shopId" to order.shopId,
                        "finalPrice" to order.finalPrice,
                        "completedAt" to order.completedAt
                    )
                )
                .await()

            /* MOVE TO ARCHIVE */

            db.collection("archived_orders")
                .document(orderId)
                .set(order)
                .await()

            /* DELETE ACTIVE ORDER */

            orderRef.delete().await()

            true

        } catch (e: Exception) {
            false
        }
    }

    /* ================= DELETE ARCHIVE ================= */

    suspend fun deleteOrder(orderId: String): Boolean {

        return try {

            db.collection("archived_orders")
                .document(orderId)
                .delete()
                .await()

            true

        } catch (e: Exception) {
            false
        }
    }
}