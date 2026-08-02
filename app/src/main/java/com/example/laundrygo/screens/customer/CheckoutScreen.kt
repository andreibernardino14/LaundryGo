package com.example.laundrygo.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.laundrygo.data.model.Address
import com.example.laundrygo.data.model.Order
import com.example.laundrygo.data.repository.AddressRepository
import com.example.laundrygo.data.repository.OrderRepository
import com.example.laundrygo.data.repository.ShopRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

private val PrimaryBlue = Color(0xFF0795D9)
private val LightGray = Color(0xFFF4F6F8)

@Composable
fun CheckoutScreen(
    navController: NavController,
    shopId: String,
    serviceName: String,
    price: String,
    orderType: String,
    bags: String
) {

    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser

    val customerId = user?.uid ?: ""
    val customerName = user?.displayName ?: "Customer"

    val orderRepository = remember { OrderRepository() }
    val shopRepository = remember { ShopRepository() }
    val addressRepository = remember { AddressRepository() }

    val scope = rememberCoroutineScope()

    var shopName by remember { mutableStateOf("Loading...") }
    var ownerId by remember { mutableStateOf("") }
    var defaultAddress by remember { mutableStateOf<Address?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val showAddress =
        orderType.contains("Pickup", true) ||
                orderType.contains("Delivery", true)

    /* ================= LOAD SHOP ================= */

    LaunchedEffect(shopId) {

        val shop = shopRepository.getShopById(shopId)

        if (shop != null) {
            shopName = shop.shopName
            ownerId = shop.ownerId
        }

        isLoading = false
    }

    /* ================= LISTEN ADDRESSES ================= */

    DisposableEffect(Unit) {

        val listener = addressRepository.listenToAddresses { list ->

            defaultAddress =
                list.firstOrNull { it.isDefault }
                    ?: list.firstOrNull()
        }

        onDispose { listener?.remove() }
    }

    val bagCount = bags.toIntOrNull() ?: 1
    val pricePerLoad = price.toDoubleOrNull() ?: 0.0
    val estimatedTotal = bagCount * pricePerLoad

    val paymentLabel =
        if (orderType.contains("Walk", true))
            "Cash Payment"
        else
            "Cash on Delivery"

    Scaffold(

        bottomBar = {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column {

                    Text(
                        "Estimated Total",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Text(
                        "₱$estimatedTotal",
                        fontSize = 20.sp
                    )
                }

                Button(
                    onClick = {

                        if (ownerId.isEmpty()) return@Button

                        val addressText =
                            if (defaultAddress != null)
                                "${defaultAddress!!.houseNumber} ${defaultAddress!!.street}, ${defaultAddress!!.barangay}"
                            else ""

                        val order = Order(
                            shopId = shopId,
                            ownerId = ownerId,
                            customerId = customerId,
                            customerName = customerName,
                            shopName = shopName,
                            serviceName = serviceName,
                            pricePerLoad = pricePerLoad,
                            bags = bagCount,
                            orderType = orderType,
                            address = addressText,
                            status = "To Pay"
                        )

                        scope.launch {

                            val success = orderRepository.createOrder(order)

                            if (success) {

                                navController.navigate("customer_main") {
                                    popUpTo("customer_main") { inclusive = false }
                                }
                            }
                        }
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue
                    )
                ) {
                    Text("Confirm Booking")
                }
            }
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LightGray)
                .padding(padding)
        ) {

            /* ================= HEADER ================= */

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryBlue)
                    .padding(20.dp)
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { navController.popBackStack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        "Booking Summary",
                        color = Color.White,
                        fontSize = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {

                /* ================= SERVICE CARD ================= */

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Column(modifier = Modifier.padding(16.dp)) {

                        Text(
                            shopName,
                            fontSize = 13.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Text(serviceName)

                            Text(
                                if (bagCount == 1)
                                    "1 Bag"
                                else
                                    "$bagCount Bags"
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            "₱$pricePerLoad per load",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            "Final price will be calculated after the shop weighs your laundry.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                /* ================= ADDRESS ================= */

                if (showAddress && defaultAddress != null) {

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        modifier = Modifier.clickable {
                            navController.navigate("saved_addresses")
                        }
                    ) {

                        Column(modifier = Modifier.padding(16.dp)) {

                            Text(
                                "Delivery Address",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            val mainAddress =
                                "${defaultAddress!!.houseNumber} ${defaultAddress!!.street}"

                            Text(
                                "$mainAddress\n${defaultAddress!!.barangay}\nBaliwag City, Bulacan"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                /* ================= PAYMENT ================= */

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {

                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(Icons.Default.Payments, contentDescription = null)

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(paymentLabel)

                        Spacer(modifier = Modifier.weight(1f))

                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = PrimaryBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }
}