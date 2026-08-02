package com.example.laundrygo.screens.owner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.laundrygo.R
import com.example.laundrygo.viewmodel.InventoryViewModel
import com.example.laundrygo.data.model.InventoryItem
import com.google.firebase.auth.FirebaseAuth

private val BrandBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF2F4F7)

@Composable
fun OwnerInventoryScreen(
    navController: NavController,
    viewModel: InventoryViewModel = viewModel()
) {

    val ownerId = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val inventory by viewModel.inventory

    var selectedTab by remember { mutableIntStateOf(2) }
    var showDialog by remember { mutableStateOf(false) }
    var editItem by remember { mutableStateOf<InventoryItem?>(null) }

    LaunchedEffect(ownerId) {
        viewModel.listen(ownerId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {

        /* ================= HEADER ================= */

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(BrandBlue)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 65.dp, end = 24.dp),
                horizontalArrangement = Arrangement.End
            ) {

                Icon(
                    Icons.Default.Notifications,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(34.dp)
                        .clickable { navController.navigate("owner_notifications") }
                )

                Spacer(modifier = Modifier.width(24.dp))

                Icon(
                    Icons.Default.ChatBubbleOutline,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(34.dp)
                        .clickable { navController.navigate("owner_chats") }
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Image(
                    painter = painterResource(R.drawable.laundrygo_logo),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .aspectRatio(3f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    "INVENTORY",
                    color = Color.White,
                    fontSize = 24.sp
                )
            }
        }

        /* ================= NAV BAR ================= */

        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 260.dp)
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                DashboardTab(Icons.Default.BarChart, selectedTab == 0) {
                    navController.navigate("owner_dashboard")
                }

                DashboardTab(Icons.Default.DeliveryDining, selectedTab == 1) {
                    navController.navigate("owner_orders")
                }

                DashboardTab(Icons.Default.Inventory2, selectedTab == 2) {}

                // INUPDATE: Pinalitan ng RateReview / Star Icon at inilipat sa "shop_reviews" route
                DashboardTab(Icons.Default.Star, selectedTab == 3) {
                    navController.navigate("shop_reviews")
                }

                DashboardTab(Icons.Default.Settings, selectedTab == 4) {
                    navController.navigate("owner_settings")
                }
            }
        }

        /* ================= CONTENT ================= */

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 360.dp)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text("Supplies Inventory", fontSize = 18.sp)

                    Button(
                        onClick = {
                            editItem = null
                            showDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandBlue
                        )
                    ) {
                        Text("+ Add Supply")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            items(inventory, key = { it.id }) { item ->

                InventoryCard(
                    item = item,
                    onEdit = {
                        editItem = item
                        showDialog = true
                    },
                    onDelete = {
                        viewModel.delete(item.id)
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }

    if (showDialog) {
        InventoryDialog(
            item = editItem,
            onDismiss = { showDialog = false },
            onSave = { name, quantity ->

                if (editItem == null) {
                    viewModel.add(ownerId, name, quantity)
                } else {
                    viewModel.update(editItem!!.id, name, quantity)
                }

                showDialog = false
            }
        )
    }
}

/* ================= CARD ================= */

@Composable
fun InventoryCard(
    item: InventoryItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    val status = when {
        item.isOutOfStock() -> "Out of Stock"
        item.isLowStock() -> "Low Stock"
        else -> "In Stock"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(item.name, fontSize = 15.sp)

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Text(
                        text = status,
                        fontSize = 13.sp,
                        color = when (status) {
                            "Low Stock" -> Color(0xFFF9A825)
                            "Out of Stock" -> Color(0xFFD32F2F)
                            else -> Color(0xFF2E7D32)
                        }
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.clickable { onEdit() }
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.clickable { onDelete() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Stock: ${item.quantity}",
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}

/* ================= DIALOG ================= */

@Composable
fun InventoryDialog(
    item: InventoryItem?,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {

    var name by remember { mutableStateOf(item?.name ?: "") }
    var quantityText by remember { mutableStateOf(item?.quantity?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                val quantity = quantityText.toIntOrNull() ?: 0
                if (name.isNotBlank()) {
                    onSave(name.trim(), quantity)
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Supply") },
        text = {
            Column {

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") }
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = { Text("Quantity") }
                )
            }
        }
    )
}