package com.example.laundrygo.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.laundrygo.data.model.DashboardAnalytics
import com.example.laundrygo.data.repository.AnalyticsRepository
import com.google.firebase.firestore.ListenerRegistration

class OwnerDashboardViewModel : ViewModel() {

    private val repository = AnalyticsRepository()
    private var listener: ListenerRegistration? = null

    var analytics = mutableStateOf(DashboardAnalytics())
        private set

    fun loadAnalytics(shopId: String) {
        listener?.remove()

        listener = repository.listenDashboardAnalytics(shopId) {
            analytics.value = it
        }
    }

    override fun onCleared() {
        super.onCleared()
        listener?.remove()
    }
}