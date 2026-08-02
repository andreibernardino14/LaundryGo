package com.example.laundrygo.data.model

data class Review(
    val id: String = "",
    val orderId: String = "",
    val shopId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerImage: String? = null, // <- Profile picture URL ng customer
    val overallRating: Int = 0,
    val qualityRating: Int = 0,
    val deliveryRating: Int = 0,
    val reviewText: String = "",
    val createdAt: Long = 0L,
    val ownerReply: String? = null,
    val ownerImage: String? = null // <- Profile picture URL ng owner/shop
)