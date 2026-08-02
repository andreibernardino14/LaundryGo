package com.example.laundrygo.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.laundrygo.data.model.InventoryItem
import com.example.laundrygo.data.repository.InventoryRepository

class InventoryViewModel : ViewModel() {

    private val repo = InventoryRepository()

    var inventory = mutableStateOf<List<InventoryItem>>(emptyList())
        private set

    /* ================= LISTEN INVENTORY ================= */

    fun listen(ownerId: String) {
        repo.listenInventory(ownerId) { list ->
            inventory.value = list
        }
    }

    /* ================= ADD SUPPLY ================= */

    fun add(ownerId: String, name: String, quantity: Int) {

        if (name.isBlank()) return
        if (quantity < 0) return

        repo.addItem(ownerId, name.trim(), quantity)
    }

    /* ================= UPDATE SUPPLY ================= */

    fun update(id: String, name: String, quantity: Int) {

        if (name.isBlank()) return
        if (quantity < 0) return

        repo.updateItem(id, name.trim(), quantity)
    }

    /* ================= DELETE SUPPLY ================= */

    fun delete(id: String) {
        repo.deleteItem(id)
    }

    /* ================= AUTO DEDUCT INVENTORY ================= */

    fun deductSuppliesForOrder(ownerId: String) {
        repo.deductSuppliesForOrder(ownerId)
    }

    /* ================= MANUAL DEDUCT (OPTIONAL) ================= */

    fun deductSingleSupply(
        ownerId: String,
        name: String,
        amount: Int
    ) {
        repo.deductSupply(ownerId, name, amount)
    }
}