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
fun OwnerInventoryScreen(
    navController: NavController
) {

    Scaffold(containerColor = ScreenBg) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            /* ───────── HEADER ───────── */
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

            /* ───────── ICON BAR ───────── */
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
                        navController.navigate("owner_orders")
                    }

                    DashboardIcon(Icons.Default.Inventory2) {
                        // current screen
                    }

                    DashboardIcon(Icons.AutoMirrored.Filled.ShowChart) {
                        navController.navigate("owner_reports")
                    }

                    DashboardIcon(Icons.Default.Settings) {
                        navController.navigate("owner_settings")
                    }
                }
            }

            /* ───────── INVENTORY CONTENT ───────── */
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp)
            ) {

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(dummyInventory()) { item ->
                        InventoryItemCard(item)
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }
}

/* ───────── INVENTORY ITEM ───────── */

@Composable
private fun InventoryItemCard(
    item: InventoryUiModel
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {
                Text(
                    text = item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Stock: ${item.stock}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = item.status,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = when (item.status) {
                    "Low Stock" -> Color(0xFFF9A825)
                    "Out of Stock" -> Color(0xFFD32F2F)
                    else -> Color(0xFF2E7D32)
                }
            )
        }
    }
}

/* ───────── DATA (BACKEND READY) ───────── */

data class InventoryUiModel(
    val name: String,
    val stock: Int,
    val status: String
)

private fun dummyInventory(): List<InventoryUiModel> {
    return listOf(
        InventoryUiModel("Laundry Detergent", 20, "In Stock"),
        InventoryUiModel("Fabric Softener", 5, "Low Stock"),
        InventoryUiModel("Bleach", 0, "Out of Stock"),
        InventoryUiModel("Plastic Bags", 120, "In Stock")
    )
}
