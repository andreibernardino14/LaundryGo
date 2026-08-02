package com.example.laundrygo.data.model

data class Address(
    val id: String = "",
    val label: String = "",
    val houseNumber: String = "",
    val blockLot: String = "",
    val street: String = "",
    val barangay: String = "",
    val city: String = "Baliwag City",
    val province: String = "Bulacan",

    val latitude: Double = 0.0,
    val longitude: Double = 0.0,

    val isDefault: Boolean = false
)