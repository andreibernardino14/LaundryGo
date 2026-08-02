package com.example.laundrygo.data.repository

import com.example.laundrygo.data.model.Address
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

class AddressRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun listenToAddresses(
        onUpdate: (List<Address>) -> Unit
    ): ListenerRegistration? {

        val uid = auth.currentUser?.uid ?: return null

        return db.collection("users")
            .document(uid)
            .collection("addresses")
            .addSnapshotListener { snapshot, _ ->

                val addresses = snapshot?.documents?.mapNotNull {
                    it.toObject(Address::class.java)?.copy(id = it.id)
                } ?: emptyList()

                // Default always first
                onUpdate(addresses.sortedByDescending { it.isDefault })
            }
    }

    suspend fun addAddress(
        label: String,
        houseNumber: String,
        blockLot: String,
        street: String,
        barangay: String,
        latitude: Double,
        longitude: Double,
        isDefault: Boolean
    ): Boolean {

        val uid = auth.currentUser?.uid ?: return false

        // Basic validation
        if (street.isBlank() || barangay.isBlank()) return false

        return try {

            val addressesRef = db.collection("users")
                .document(uid)
                .collection("addresses")

            // If new address is default → unset previous defaults
            if (isDefault) {
                val snapshot = addressesRef.get().await()
                snapshot.documents.forEach {
                    addressesRef.document(it.id)
                        .update("isDefault", false)
                }
            }

            val newAddress = hashMapOf(
                "label" to label,
                "houseNumber" to houseNumber,
                "blockLot" to blockLot,
                "street" to street,
                "barangay" to barangay,
                "city" to "Baliwag City",
                "province" to "Bulacan",
                "isDefault" to isDefault,
                "latitude" to latitude,
                "longitude" to longitude,
            )

            addressesRef.add(newAddress).await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun setDefaultAddress(addressId: String) {

        val uid = auth.currentUser?.uid ?: return

        val addressesRef = db.collection("users")
            .document(uid)
            .collection("addresses")

        val snapshot = addressesRef.get().await()

        snapshot.documents.forEach {
            addressesRef.document(it.id)
                .update("isDefault", it.id == addressId)
        }
    }

    suspend fun getDefaultAddress(): Address? {

        val uid = auth.currentUser?.uid ?: return null

        return try {

            val snapshot = db.collection("users")
                .document(uid)
                .collection("addresses")
                .whereEqualTo("isDefault", true)
                .limit(1)
                .get()
                .await()

            val document = snapshot.documents.firstOrNull() ?: return null

            document.toObject(Address::class.java)?.copy(
                id = document.id
            )

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun deleteAddress(addressId: String): Boolean {

        val uid = auth.currentUser?.uid ?: return false

        return try {

            db.collection("users")
                .document(uid)
                .collection("addresses")
                .document(addressId)
                .delete()
                .await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /* ================= UPDATED FOR EDIT ADDRESS ================= */
    suspend fun updateAddress(
        id: String,
        label: String,
        houseNumber: String = "",
        blockLot: String = "",
        street: String,
        barangay: String,
        latitude: Double = 0.0,
        longitude: Double = 0.0
    ): Boolean {

        val uid = auth.currentUser?.uid ?: return false

        return try {

            val updates = mapOf(
                "label" to label,
                "houseNumber" to houseNumber,
                "blockLot" to blockLot,
                "street" to street,
                "barangay" to barangay,
                "latitude" to latitude,
                "longitude" to longitude
            )

            db.collection("users")
                .document(uid)
                .collection("addresses")
                .document(id)
                .update(updates)
                .await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}