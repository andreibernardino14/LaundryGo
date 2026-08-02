package com.example.laundrygo.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laundrygo.data.model.Order
import com.example.laundrygo.data.repository.InventoryRepository
import com.example.laundrygo.data.repository.OrderRepository
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

class OrderViewModel : ViewModel() {

    private val repository = OrderRepository()
    private val inventoryRepository = InventoryRepository()

    private var ownerListener: ListenerRegistration? = null
    private var customerListener: ListenerRegistration? = null
    private var archiveListener: ListenerRegistration? = null

    var orders = mutableStateOf<List<Order>>(emptyList())
        private set

    var archivedOrders = mutableStateOf<List<Order>>(emptyList())
        private set

    var isLoading = mutableStateOf(false)
        private set


    /* ================= OWNER ACTIVE ORDERS ================= */

    fun listenOwnerOrders(ownerId: String) {

        isLoading.value = true

        ownerListener?.remove()

        ownerListener =
            repository.listenToOrders(ownerId) { orderList ->

                orders.value =
                    orderList.sortedByDescending { it.createdAt }

                isLoading.value = false
            }
    }


    /* ================= ARCHIVED ORDERS ================= */

    fun listenArchivedOrders(ownerId: String) {

        archiveListener?.remove()

        archiveListener =
            repository.listenArchivedOrders(ownerId) { orderList ->

                archivedOrders.value =
                    orderList.sortedByDescending {
                        it.completedAt ?: it.createdAt
                    }
            }
    }


    /* ================= CUSTOMER ORDERS ================= */

    fun listenCustomerOrders() {

        isLoading.value = true

        customerListener?.remove()

        customerListener =
            repository.listenToCustomerOrders { orderList ->

                orders.value =
                    orderList.sortedByDescending { it.createdAt }

                isLoading.value = false
            }
    }


    /* ================= CREATE ORDER ================= */

    fun createOrder(order: Order) {

        viewModelScope.launch {

            try {

                repository.createOrder(order)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    /* ================= UPDATE STATUS ================= */

    fun updateStatus(
        orderId: String,
        newStatus: String
    ) {

        viewModelScope.launch {

            try {

                repository.updateOrderStatus(
                    orderId = orderId,
                    newStatus = newStatus
                )

                /* INVENTORY DEDUCTION */

                if (newStatus == "Completed") {

                    val order =
                        orders.value.find { it.orderId == orderId }

                    if (order != null && !order.inventoryDeducted) {

                        val loads =
                            order.finalLoads ?: order.bags

                        inventoryRepository.deductSupply(
                            order.ownerId,
                            "Plastic Bag",
                            loads
                        )

                        val service =
                            order.serviceName.lowercase()

                        val isWashService =
                            service.contains("wash") ||
                                    service.contains("full")

                        if (isWashService) {

                            inventoryRepository.deductSupply(
                                order.ownerId,
                                "Detergent",
                                loads
                            )

                            inventoryRepository.deductSupply(
                                order.ownerId,
                                "Fabric Softener",
                                loads
                            )
                        }
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    /* ================= UPDATE FINAL WEIGHT & PRICE WITH DISCOUNT ================= */

    fun updateFinalWeight(
        orderId: String,
        finalKilo: Double,
        pricePerLoad: Double,
        discount: Double = 0.0,
        calculatedFinalPrice: Double = 0.0
    ) {

        viewModelScope.launch {

            try {

                repository.updateFinalWeight(
                    orderId = orderId,
                    finalKilo = finalKilo,
                    pricePerLoad = pricePerLoad,
                    discount = discount,
                    finalPrice = calculatedFinalPrice
                )

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    /* ================= ARCHIVE AFTER CUSTOMER RATING ================= */

    fun archiveAfterRating(orderId: String) {

        viewModelScope.launch {

            try {

                val success =
                    repository.archiveAfterRating(orderId)

                if (success) {

                    orders.value =
                        orders.value.filter {
                            it.orderId != orderId
                        }
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    /* ================= DELETE ARCHIVED ORDER ================= */

    fun deleteOrder(orderId: String) {

        viewModelScope.launch {

            try {

                val success =
                    repository.deleteOrder(orderId)

                if (success) {

                    archivedOrders.value =
                        archivedOrders.value.filter {
                            it.orderId != orderId
                        }
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    /* ================= CLEAN LISTENERS ================= */

    override fun onCleared() {
        super.onCleared()

        ownerListener?.remove()
        customerListener?.remove()
        archiveListener?.remove()
    }
}