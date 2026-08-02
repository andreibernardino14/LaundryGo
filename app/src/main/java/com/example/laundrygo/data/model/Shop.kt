package com.example.laundrygo.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

data class Shop(
    var id: String = "",
    val ownerId: String = "",
    val shopName: String = "",
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val phoneNumber: String = "",

    // --- PROMO FIELDS ---
    val discountAmount: Double = 0.0,
    val minLoads: Int = 0,

    @get:PropertyName("isPromoActive")
    @set:PropertyName("isPromoActive")
    @field:PropertyName("isPromoActive")
    var isPromoActive: Boolean = false,

    val promoText: String = "",

    // --- PRICING & SERVICES ---
    val maxKilo: String = "30",
    val washPrice: String = "",
    val dryPrice: String = "",
    val foldPrice: String = "",
    val fullServicePrice: String = "",

    // --- STATUS & RATINGS ---
    val verificationStatus: String = "pending",
    val rating: Double = 0.0,
    val totalReviews: Long = 0,

    // --- IMAGES ---
    val profileImageUrl: String = "",
    val coverImageUrl: String = "",

    // --- SERVICE TYPES ---
    @get:PropertyName("walkIn")
    @set:PropertyName("walkIn")
    @field:PropertyName("walkIn")
    var walkIn: Boolean = true,

    @get:PropertyName("pickupDelivery")
    @set:PropertyName("pickupDelivery")
    @field:PropertyName("pickupDelivery")
    var pickupDelivery: Boolean = false,

    val createdAt: Timestamp? = Timestamp.now()
)