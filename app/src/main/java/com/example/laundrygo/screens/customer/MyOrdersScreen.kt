package com.example.laundrygo.screens.customer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.laundrygo.data.model.Order
import com.example.laundrygo.viewmodel.OrderViewModel

private val BrandBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF6F8FA)
private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)

data class TabItem(
    val title: String,
    val icon: ImageVector
)

@Composable
fun MyOrdersScreen(
    navController: NavController,
    viewModel: OrderViewModel = viewModel()
) {
    val orders by viewModel.orders
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.listenCustomerOrders()
    }

    val tabs = listOf(
        TabItem("To Pick-Up", Icons.Default.Inventory),
        TabItem("In Progress", Icons.Default.Autorenew),
        TabItem("Out for Delivery", Icons.Default.LocalShipping),
        TabItem("Ready to Pick-Up", Icons.Default.Storefront),
        TabItem("Completed", Icons.Default.TaskAlt)
    )

    // FILTER ORDERS ACCORDING TO NEW TABS
    val filteredOrders = remember(selectedTab, orders) {
        when (selectedTab) {
            0 -> orders.filter { it.status.equals("To Pick-Up", true) || it.status.equals("To Pickup", true) }
            1 -> orders.filter { it.status.equals("In Progress", true) || it.status.equals("Processing", true) || it.status.equals("Washing", true) }
            2 -> orders.filter { it.status.equals("Out for Delivery", true) || it.status.equals("For Delivery", true) }
            3 -> orders.filter { it.status.equals("Ready to Pick-Up", true) || it.status.equals("Ready for Pickup", true) || it.status.equals("Ready", true) }
            4 -> orders.filter { it.status.equals("Completed", true) && it.isRated != true }
            else -> orders
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {

        /* ---------------- HEADER & TABS ---------------- */
        Surface(
            color = BrandBlue,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "My Laundry Orders",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = BrandBlue,
                    contentColor = Color.White,
                    edgePadding = 12.dp,
                    indicator = { tabPositions ->
                        if (selectedTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                height = 3.dp,
                                color = Color.White
                            )
                        }
                    },
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = selectedTab == index
                        Tab(
                            selected = isSelected,
                            onClick = { selectedTab = index },
                            modifier = Modifier.padding(vertical = 8.dp),
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = tab.title,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }

        /* ---------------- ORDER LIST & EMPTY STATES ---------------- */
        AnimatedVisibility(
            visible = filteredOrders.isEmpty(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = CircleShape,
                        color = Color(0xFFE2E8F0)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = tabs[selectedTab].icon,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No orders in '${tabs[selectedTab].title}'",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Active orders and history will appear here.",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                }
            }
        }

        if (filteredOrders.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(
                    items = filteredOrders,
                    key = { it.orderId }
                ) { order ->
                    CustomerOrderCard(
                        order = order,
                        onRateClick = {
                            navController.navigate("rate_order_screen/${order.orderId}/${order.shopId}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CustomerOrderCard(
    order: Order,
    onRateClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            /* --- TOP HEADER (SHOP NAME & STATUS BADGE) --- */
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BrandBlue.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = null,
                            tint = BrandBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = order.shopName.ifEmpty { "Laundry Shop" },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OrderStatusChip(status = order.status)
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 1.dp,
                color = Color(0xFFF1F5F9)
            )

            /* --- ORDER DETAILS BODY --- */
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Service",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Text(
                        text = order.serviceName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Quantity / Bag",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Text(
                        text = if (order.bags == 1) "1 Bag" else "${order.bags} Bags",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                }
            }

            if (order.orderType.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Type: ${order.orderType}",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                thickness = 1.dp,
                color = Color(0xFFF1F5F9)
            )

            /* --- FOOTER (PRICE & ACTIONS) --- */
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Price",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    if (order.finalPrice != null && order.finalPrice > 0) {
                        Text(
                            text = "₱${String.format("%.2f", order.finalPrice)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandBlue
                        )
                    } else {
                        Text(
                            text = "Calculating weight...",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFE65100) // Orange warning color
                        )
                    }
                }

                /* RATE BUTTON FOR COMPLETED */
                if (order.status.equals("Completed", true) && order.isRated != true) {
                    Button(
                        onClick = onRateClick,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Rate Service",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/* --- DYNAMIC STATUS CHIP BADGE --- */
@Composable
fun OrderStatusChip(status: String) {
    val (bgColor, textColor) = when {
        status.equals("Completed", true) ->
            Color(0xFFE8F5E9) to Color(0xFF2E7D32) // Green
        status.contains("Ready", true) ->
            Color(0xFFE0F7FA) to Color(0xFF00695C) // Cyan / Dark Green
        status.contains("In Progress", true) || status.contains("Processing", true) || status.contains("Washing", true) ->
            Color(0xFFFFF3E0) to Color(0xFFE65100) // Orange
        status.contains("Delivery", true) || status.contains("Pick-Up", true) || status.contains("Pickup", true) ->
            Color(0xFFE3F2FD) to Color(0xFF1565C0) // Light Blue to Deep Blue
        else ->
            Color(0xFFF1F5F9) to TextDark // Neutral Gray
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        border = BorderStroke(0.5.dp, textColor.copy(alpha = 0.3f))
    ) {
        Text(
            text = status,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}