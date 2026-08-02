package com.example.laundrygo.data.model

data class ReportItem(
    val id: String = "",
    val ownerId: String = "",
    val date: String = "",
    val branch: String = "",
    val serviceType: String = "",
    val customerName: String = "",
    val weight: Double = 0.0, // <-- Siguraduhing "weight" ang pangalan dito
    val totalAmount: Double = 0.0
)