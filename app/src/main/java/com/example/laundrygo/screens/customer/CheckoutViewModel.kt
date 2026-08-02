package com.example.laundrygo.screens.customer

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class CheckoutData(
    val serviceName: String = "",
    val pricePerKg: Double = 0.0,
    val kilo: Double = 1.0
)

class CheckoutViewModel : ViewModel() {

    private val _checkoutData = MutableStateFlow(CheckoutData())
    val checkoutData: StateFlow<CheckoutData> = _checkoutData

    fun setCheckoutData(
        serviceName: String,
        pricePerKg: Double,
        kilo: Double
    ) {
        _checkoutData.value = CheckoutData(
            serviceName,
            pricePerKg,
            kilo
        )
    }
}