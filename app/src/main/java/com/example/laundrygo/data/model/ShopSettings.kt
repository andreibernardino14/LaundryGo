package com.example.laundrygo.data.model

data class ShopSettings(
    val shopName: String = "",
    val imageUrl: String = "",
    val maxKilo: String = "30",

    val phoneNumber: String = "",

    val washPrice: String = "",
    val dryPrice: String = "",
    val foldPrice: String = "",
    val fullServicePrice: String = "",

    val profileImageUrl: String = "",
    val coverImageUrl: String = "",

    val walkIn: Boolean = true,
    val pickupDelivery: Boolean = false
)