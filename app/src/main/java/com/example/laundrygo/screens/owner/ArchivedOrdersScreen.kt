package com.example.laundrygo.screens.owner

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.laundrygo.data.model.Order
import com.example.laundrygo.viewmodel.OrderViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

private val BrandBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF4F6F8)

@Composable
fun ArchivedOrdersScreen(
    navController: NavController,
    viewModel: OrderViewModel = viewModel()
) {

    val ownerId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    val archivedOrders by viewModel.archivedOrders

    LaunchedEffect(ownerId) {
        if (ownerId.isNotEmpty()) {
            viewModel.listenArchivedOrders(ownerId)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {

        /* HEADER */

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(BrandBlue)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { navController.popBackStack() }
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    "Archived Orders",
                    color = Color.White,
                    fontSize = 20.sp
                )
            }
        }

        /* LIST */

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 130.dp)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            if (archivedOrders.isEmpty()) {

                item {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 100.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(40.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            "No archived orders yet",
                            color = Color.Gray
                        )
                    }
                }
            }

            items(archivedOrders) { order ->

                ArchivedOrderCard(
                    order = order,
                    navController = navController,
                    viewModel = viewModel
                )
            }

            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }
}

@Composable
fun ArchivedOrderCard(
    order: Order,
    navController: NavController,
    viewModel: OrderViewModel
) {

    val scope = rememberCoroutineScope()
    var showDeleteDialog by remember { mutableStateOf(false) }

    val displayName =
        order.customerName.takeIf { it.isNotBlank() } ?: "Customer"

    val completedDate =
        order.completedAt?.let {
            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                .format(Date(it))
        } ?: "Today"

    val pesoFormatter =
        NumberFormat.getCurrencyInstance(Locale("en", "PH"))

    val totalPrice =
        pesoFormatter.format(order.finalPrice ?: 0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(displayName, fontSize = 17.sp)

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "Completed • $completedDate",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                order.serviceName,
                fontSize = 14.sp,
                color = BrandBlue
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column {
                    Text("Weight", fontSize = 11.sp, color = Color.Gray)
                    Text("${order.finalKilo ?: 0} kg")
                }

                Column {
                    Text("Loads", fontSize = 11.sp, color = Color.Gray)
                    Text("${order.finalLoads ?: 0}")
                }

                Column {
                    Text("Total", fontSize = 11.sp, color = Color.Gray)
                    Text(totalPrice)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {

                IconButton(
                    onClick = {

                        val encodedName = Uri.encode(displayName)

                        navController.navigate(
                            "owner_chat/${order.customerId}/$encodedName"
                        )
                    }
                ) {
                    Icon(Icons.Default.ChatBubbleOutline, null, tint = BrandBlue)
                }

                IconButton(
                    onClick = { showDeleteDialog = true }
                ) {
                    Icon(Icons.Default.DeleteOutline, null, tint = Color.Red)
                }
            }
        }
    }

    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },

            title = { Text("Delete archived order?") },

            text = { Text("This order will be permanently removed.") },

            confirmButton = {

                TextButton(
                    onClick = {

                        showDeleteDialog = false

                        scope.launch {
                            viewModel.deleteOrder(order.orderId)
                        }
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },

            dismissButton = {

                TextButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}