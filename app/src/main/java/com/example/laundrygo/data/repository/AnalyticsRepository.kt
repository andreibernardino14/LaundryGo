package com.example.laundrygo.data.repository

import com.example.laundrygo.data.model.DashboardAnalytics
import com.example.laundrygo.data.model.SalesData
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AnalyticsRepository {

    private val db = FirebaseFirestore.getInstance()

    /* ================= DASHBOARD ================= */

    fun listenDashboardAnalytics(
        shopId: String,
        onResult: (DashboardAnalytics) -> Unit
    ): ListenerRegistration {

        return db.collection("sales_analytics")
            .whereEqualTo("shopId", shopId)
            .addSnapshotListener { snapshot, _ ->

                val docs = snapshot?.documents ?: emptyList()

                val totalServices = docs.size

                val revenue = docs.sumOf {
                    it.getDouble("finalPrice") ?: 0.0
                }

                onResult(
                    DashboardAnalytics(
                        totalServices = totalServices,
                        completedServices = totalServices,
                        revenue = revenue,
                        activeCustomers = 0
                    )
                )
            }
    }

    /* ================= SALES PER DAY ================= */

    fun getSalesPerDay(
        shopId: String,
        onResult: (List<SalesData>) -> Unit
    ) {

        db.collection("sales_analytics")
            .whereEqualTo("shopId", shopId)
            .get()
            .addOnSuccessListener { snapshot ->

                val days = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")
                val salesMap = mutableMapOf<String, Double>()

                days.forEach { salesMap[it] = 0.0 }

                snapshot.documents.forEach { doc ->

                    val time = doc.getLong("completedAt") ?: return@forEach

                    val calendar = Calendar.getInstance()
                    calendar.time = Date(time)

                    val day = when (calendar.get(Calendar.DAY_OF_WEEK)) {
                        Calendar.MONDAY -> "Mon"
                        Calendar.TUESDAY -> "Tue"
                        Calendar.WEDNESDAY -> "Wed"
                        Calendar.THURSDAY -> "Thu"
                        Calendar.FRIDAY -> "Fri"
                        Calendar.SATURDAY -> "Sat"
                        Calendar.SUNDAY -> "Sun"
                        else -> "Mon"
                    }

                    val amount = doc.getDouble("finalPrice") ?: 0.0

                    salesMap[day] = (salesMap[day] ?: 0.0) + amount
                }

                val result = days.map { SalesData(it, salesMap[it] ?: 0.0) }

                onResult(result)
            }
    }

    /* ================= SALES PER WEEK ================= */

    fun getSalesPerWeek(
        shopId: String,
        onResult: (List<SalesData>) -> Unit
    ) {

        db.collection("sales_analytics")
            .whereEqualTo("shopId", shopId)
            .get()
            .addOnSuccessListener { snapshot ->

                val weeks = listOf("W1","W2","W3","W4","W5")
                val salesMap = mutableMapOf<String, Double>()

                weeks.forEach { salesMap[it] = 0.0 }

                snapshot.documents.forEach { doc ->

                    val time = doc.getLong("completedAt") ?: return@forEach

                    val calendar = Calendar.getInstance(Locale.ENGLISH)
                    calendar.time = Date(time)

                    val week = "W${calendar.get(Calendar.WEEK_OF_MONTH)}"

                    val amount = doc.getDouble("finalPrice") ?: 0.0

                    salesMap[week] = (salesMap[week] ?: 0.0) + amount
                }

                val result = weeks.map { SalesData(it, salesMap[it] ?: 0.0) }

                onResult(result)
            }
    }

    /* ================= SALES PER MONTH ================= */

    fun getSalesPerMonth(
        shopId: String,
        onResult: (List<SalesData>) -> Unit
    ) {

        db.collection("sales_analytics")
            .whereEqualTo("shopId", shopId)
            .get()
            .addOnSuccessListener { snapshot ->

                val months = listOf(
                    "Jan","Feb","Mar","Apr","May","Jun",
                    "Jul","Aug","Sep","Oct","Nov","Dec"
                )

                val salesMap = mutableMapOf<String, Double>()

                months.forEach { salesMap[it] = 0.0 }

                snapshot.documents.forEach { doc ->

                    val time = doc.getLong("completedAt") ?: return@forEach

                    val calendar = Calendar.getInstance()
                    calendar.time = Date(time)

                    val month = months[calendar.get(Calendar.MONTH)]

                    val amount = doc.getDouble("finalPrice") ?: 0.0

                    salesMap[month] = (salesMap[month] ?: 0.0) + amount
                }

                val result = months.map { SalesData(it, salesMap[it] ?: 0.0) }

                onResult(result)
            }
    }
}