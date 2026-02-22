package com.example.laundrygo.screens.owner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.laundrygo.R

private val PrimaryBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF4F6F8)

@Composable
fun OwnerOrderListScreen(
    navController: NavController
) {

    Scaffold(containerColor = ScreenBg) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .background(PrimaryBlue)
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, end = 20.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Icon(Icons.Default.Notifications, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(18.dp))
                    Icon(Icons.AutoMirrored.Filled.Chat, null, tint = Color.White)
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Image(
                        painter = painterResource(R.drawable.laundrygo_logo),
                        contentDescription = null,
                        modifier = Modifier.height(96.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "SHOP DASHBOARD",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .offset(y = (-36).dp),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {

                    DashboardIcon(Icons.Default.BarChart) {
                        navController.navigate("owner_dashboard")
                    }

                    DashboardIcon(Icons.AutoMirrored.Filled.List) {

                    }

                    DashboardIcon(Icons.Default.Inventory2) {
                        navController.navigate("owner_inventory")
                    }

                    DashboardIcon(Icons.AutoMirrored.Filled.ShowChart) {
                        navController.navigate("owner_reports")
                    }

                    DashboardIcon(Icons.Default.Settings) {
                        navController.navigate("owner_settings")
                    }
                }
            }

            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp)
            ) {

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(dummyOrders()) { order ->
                        OrderItem(order)
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}


@Composable
private fun OrderItem(
    order: OrderUiModel
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column {
                Text(
                    text = order.customerName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Order No: ${order.orderId}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Text(
                    text = "Total: ₱${order.amount}",
                    fontSize = 12.sp
                )
            }

            Text(
                text = order.status,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = when (order.status) {
                    "For Delivery" -> Color(0xFF1E88E5)
                    "Pick-up" -> Color(0xFFF9A825)
                    "Completed" -> Color(0xFF2E7D32)
                    else -> Color.Gray
                }
            )
        }
    }
}


data class OrderUiModel(
    val orderId: String,
    val customerName: String,
    val status: String,
    val amount: String
)

private fun dummyOrders(): List<OrderUiModel> {
    return listOf(
        OrderUiModel("1001", "Andrei Bernardino", "For Delivery", "700"),
        OrderUiModel("1002", "Janus Santos", "Pick-up", "170"),
        OrderUiModel("1003", "Robert Liwanag", "Completed", "170")
    )
}
