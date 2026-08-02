package com.example.laundrygo.data.model

data class InventoryItem(
    val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val quantity: Int = 0,

    // for tracking
    val totalUsed: Int = 0,

    // optional: timestamp for last update
    val lastUpdated: Long = System.currentTimeMillis()
) {

    fun isLowStock(): Boolean {
        return quantity in 1..5
    }

    fun isOutOfStock(): Boolean {
        return quantity == 0
    }

}