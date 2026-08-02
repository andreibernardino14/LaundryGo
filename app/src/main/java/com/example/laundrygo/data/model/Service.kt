package com.example.laundrygo.data.model

data class Service(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val pricingType: String = "PER_LOAD",
    val description: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)