package com.example.laundrygo.screens.owner

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.laundrygo.R
import com.example.laundrygo.data.model.Order
import com.example.laundrygo.viewmodel.OrderViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.math.ceil

private val BrandBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF2F4F7)

@Composable
fun OwnerOrderListScreen(
    navController: NavController,
    viewModel: OrderViewModel = viewModel()
) {

    val ownerId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val orders by viewModel.orders
    var selectedTab by remember { mutableIntStateOf(1) }

    LaunchedEffect(ownerId) {
        if (ownerId.isNotEmpty()) {
            viewModel.listenOwnerOrders(ownerId)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {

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
                    null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(34.dp)
                        .clickable {
                            navController.navigate("owner_notifications")
                        }
                )

                Spacer(modifier = Modifier.width(24.dp))

                Icon(
                    Icons.Default.ChatBubbleOutline,
                    null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(34.dp)
                        .clickable {
                            navController.navigate("owner_chats")
                        }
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
                    text = "ORDER LIST",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Normal // Hindi na bold ang text
                )
            }
        }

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

                DashboardTab(Icons.Default.DeliveryDining, selectedTab == 1) {}

                DashboardTab(Icons.Default.Inventory2, selectedTab == 2) {
                    navController.navigate("owner_inventory")
                }

                DashboardTab(Icons.Default.Star, selectedTab == 3) {
                    navController.navigate("shop_reviews")
                }

                DashboardTab(Icons.Default.Settings, selectedTab == 4) {
                    navController.navigate("owner_settings")
                }
            }
        }

        val activeOrders = orders.filter { !it.status.equals("Completed", true) }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 360.dp)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            items(
                items = activeOrders,
                key = { it.orderId }
            ) { order ->

                OwnerOrderCard(
                    order = order,
                    navController = navController,
                    onWeightSubmit = { kilo, customDiscount ->
                        val calculatedLoads = ceil(kilo / 8).toInt()
                        val rawPrice = calculatedLoads * order.pricePerLoad
                        val finalPriceCalculated = if (rawPrice - customDiscount > 0) rawPrice - customDiscount else 0.0

                        viewModel.updateFinalWeight(
                            orderId = order.orderId,
                            finalKilo = kilo,
                            pricePerLoad = order.pricePerLoad,
                            discount = customDiscount,
                            calculatedFinalPrice = finalPriceCalculated
                        )
                    },
                    onStatusUpdate = { status ->
                        viewModel.updateStatus(
                            orderId = order.orderId,
                            newStatus = status
                        )
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerOrderCard(
    order: Order,
    navController: NavController,
    onWeightSubmit: (Double, Double) -> Unit,
    onStatusUpdate: (String) -> Unit
) {

    val db = FirebaseFirestore.getInstance()

    var displayName by remember { mutableStateOf(order.customerName) }
    var customerPhone by remember { mutableStateOf("") }

    // I-fetch ang Name at Phone Number ng customer mula sa Firestore users collection
    LaunchedEffect(order.customerId) {
        if (order.customerId.isNotEmpty()) {
            db.collection("users")
                .document(order.customerId)
                .get()
                .addOnSuccessListener { doc ->
                    if (displayName.isBlank()) {
                        displayName = doc.getString("fullName") ?: "Unknown Customer"
                    }
                    customerPhone = doc.getString("phoneNumber")
                        ?: doc.getString("phone")
                                ?: ""
                }
        }
    }

    var kiloInput by remember { mutableStateOf("") }
    var promoDiscountInput by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var showCompleteDialog by remember { mutableStateOf(false) }

    val isPickupOrDelivery = order.orderType.contains("Pickup", true) || order.orderType.contains("Delivery", true)

    // Dynamic Statuses:
    // Pickup & Delivery: To Pick-Up -> In Progress -> Out for Delivery -> Ready to Pick-Up -> Completed
    // Walk-In: In Progress -> Ready to Pick-Up -> Completed
    val statuses = if (isPickupOrDelivery) {
        listOf(
            "To Pick-Up",
            "In Progress",
            "Out for Delivery",
            "Ready to Pick-Up",
            "Completed"
        )
    } else {
        listOf(
            "In Progress",
            "Ready to Pick-Up",
            "Completed"
        )
    }

    val kilo = kiloInput.toDoubleOrNull()
    val discount = promoDiscountInput.toDoubleOrNull() ?: 0.0
    val loads = if (kilo != null && kilo > 0) ceil(kilo / 8).toInt() else 0
    val rawTotal = loads * order.pricePerLoad
    val finalTotal = if (rawTotal - discount > 0) rawTotal - discount else 0.0

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(
                    text = if (displayName.isBlank()) "Loading..." else displayName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        val encodedName = Uri.encode(displayName)
                        navController.navigate("owner_chat/${order.customerId}/$encodedName")
                    }
                ) {
                    Icon(Icons.Default.Chat, null, tint = BrandBlue)
                }
            }

            /* --- PHONE NUMBER DISPLAY --- */
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (customerPhone.isNotEmpty()) customerPhone else "No phone provided",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Order Type: ${order.orderType}",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (isPickupOrDelivery) {
                if (order.address.isNotEmpty()) {
                    Text(
                        text = "Address:",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = order.address,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            Text(
                text = "Service: ${order.serviceName}",
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (order.bags == 1) "1 Bag" else "${order.bags} Bags",
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            /* --- WEIGHT & PRICE CALCULATION SECTION --- */
            if (order.finalKilo == null) {

                OutlinedTextField(
                    value = kiloInput,
                    onValueChange = { kiloInput = it },
                    label = { Text("Enter Final Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = promoDiscountInput,
                    onValueChange = { promoDiscountInput = it },
                    label = { Text("Promo / Discount Amount (₱)") },
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (kilo != null && kilo > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Loads: $loads")
                    Text("Subtotal: ₱$rawTotal", color = Color.Gray)
                    if (discount > 0) {
                        Text("Discount: -₱$discount", color = Color(0xFF00B14F), fontWeight = FontWeight.Bold)
                    }
                    Text("Final Total: ₱$finalTotal", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        if (kilo != null && kilo > 0) {
                            onWeightSubmit(kilo, discount)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Text("Confirm Weight & Price")
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "⚠️ Please confirm weight & price first to update order status.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

            } else {

                /* --- STATUS DROPDOWN (LALABAS LAMANG PAGKATAPOS MAG-WEIGH) --- */
                Text("Final Weight: ${order.finalKilo} kg", fontWeight = FontWeight.SemiBold)
                Text("Loads: ${order.finalLoads ?: 0}")
                Text("Total Price: ₱${order.finalPrice ?: 0}", fontWeight = FontWeight.Bold, color = BrandBlue, fontSize = 16.sp)

                Spacer(modifier = Modifier.height(12.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {

                    OutlinedTextField(
                        value = order.status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Order Status") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {

                        statuses.forEach { status ->

                            DropdownMenuItem(
                                text = { Text(status) },
                                onClick = {

                                    expanded = false

                                    if (status == "Completed") {
                                        showCompleteDialog = true
                                    } else {
                                        onStatusUpdate(status)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCompleteDialog) {

        AlertDialog(
            onDismissRequest = { showCompleteDialog = false },
            title = { Text("Complete Order?") },
            text = {
                Text("This order will be archived and removed from the Order List.")
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        showCompleteDialog = false
                        onStatusUpdate("Completed")
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = { showCompleteDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}