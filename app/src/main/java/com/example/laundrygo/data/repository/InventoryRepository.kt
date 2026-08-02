package com.example.laundrygo.data.repository

import com.example.laundrygo.data.model.InventoryItem
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject

class InventoryRepository {

    private val db = FirebaseFirestore.getInstance()

    /* ================= LISTEN INVENTORY ================= */

    fun listenInventory(
        ownerId: String,
        onUpdate: (List<InventoryItem>) -> Unit
    ) {

        db.collection("inventory")
            .whereEqualTo("ownerId", ownerId)
            .addSnapshotListener { snapshot, _ ->

                val list = snapshot?.documents?.mapNotNull {

                    val item = it.toObject(InventoryItem::class.java)
                    item?.copy(id = it.id)

                } ?: emptyList()

                onUpdate(list)
            }
    }

    /* ================= ADD ITEM ================= */

    fun addItem(ownerId: String, name: String, quantity: Int) {

        db.collection("inventory")
            .add(
                mapOf(
                    "ownerId" to ownerId,
                    "name" to name,
                    "quantity" to quantity,
                    "totalUsed" to 0,
                    "lastUpdated" to System.currentTimeMillis()
                )
            )
    }

    /* ================= UPDATE ITEM ================= */

    fun updateItem(id: String, name: String, quantity: Int) {

        db.collection("inventory")
            .document(id)
            .update(
                mapOf(
                    "name" to name,
                    "quantity" to quantity,
                    "lastUpdated" to System.currentTimeMillis()
                )
            )
    }

    /* ================= DELETE ITEM ================= */

    fun deleteItem(id: String) {
        db.collection("inventory")
            .document(id)
            .delete()
    }

    /* ================= AUTOMATIC STOCK DEDUCTION ================= */

    fun deductSupply(ownerId: String, supplyName: String, amount: Int) {

        val ref = db.collection("inventory")

        ref.whereEqualTo("ownerId", ownerId)
            .whereEqualTo("name", supplyName)
            .get()
            .addOnSuccessListener { result ->

                for (doc in result.documents) {

                    val current = doc.getLong("quantity") ?: 0
                    val newStock = (current - amount).coerceAtLeast(0)

                    doc.reference.update(
                        mapOf(
                            "quantity" to newStock,
                            "totalUsed" to FieldValue.increment(amount.toLong()),
                            "lastUpdated" to System.currentTimeMillis()
                        )
                    )
                }
            }
    }

    /* ================= DEDUCT ALL SUPPLIES FOR ORDER ================= */

    fun deductSuppliesForOrder(ownerId: String) {

        // every laundry order uses these supplies

        deductSupply(ownerId, "Detergent", 1)
        deductSupply(ownerId, "Fabric Softener", 1)
        deductSupply(ownerId, "Plastic Bag", 1)
    }

}