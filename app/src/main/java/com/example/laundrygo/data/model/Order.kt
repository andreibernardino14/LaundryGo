package com.example.laundrygo.data.model

data class Order(

    /* ================= IDENTIFIERS ================= */

    val orderId: String = "",
    val shopId: String = "",
    val ownerId: String = "",
    val customerId: String = "",


    /* ================= BASIC INFO ================= */

    val shopName: String = "",
    val customerName: String = "",
    val serviceName: String = "",


    /* ================= SERVICE DETAILS ================= */

    val pricePerLoad: Double = 0.0,
    val bags: Int = 1,
    val orderType: String = "Walk-In",
    val address: String = "",


    /* ================= ORDER STATUS ================= */

    val status: String = "To Pay",

    /*
        Possible values:

        To Pay
        Confirmed
        Washing
        Ready
        Completed
        Cancelled
    */


    /* ================= FINAL COMPUTATION ================= */

    val finalKilo: Double? = null,
    val finalLoads: Int? = null,
    val finalPrice: Double? = null,


    /* ================= REVIEW ================= */

    // used to hide order after rating
    val isRated: Boolean = false,


    /* ================= INVENTORY TRACKING ================= */

    // ensures supplies are deducted only once
    val inventoryDeducted: Boolean = false,


    /* ================= TIMESTAMPS ================= */

    // when order was created
    val createdAt: Long = System.currentTimeMillis(),

    // when order was completed
    val completedAt: Long? = null
)