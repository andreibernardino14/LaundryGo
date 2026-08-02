package com.example.laundrygo.screens.customer

import android.location.Location
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.laundrygo.R
import com.example.laundrygo.data.model.Shop
import com.example.laundrygo.data.repository.AddressRepository
import com.example.laundrygo.viewmodel.ShopViewModel

private val PrimaryBlue = Color(0xFF0795D9)
private val LaundryGoGreen = Color(0xFF00B14F)
private val LightBg = Color(0xFFF7F7F7)

@Composable
fun CustomerHomeScreen(
    navController: NavController,
    viewModel: ShopViewModel = viewModel()
) {
    val shops by viewModel.shops
    val addressRepository = remember { AddressRepository() }

    var customerLatitude by remember { mutableDoubleStateOf(0.0) }
    var customerLongitude by remember { mutableDoubleStateOf(0.0) }
    var searchText by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    LaunchedEffect(Unit) {
        viewModel.loadApprovedShops()

        val defaultAddress = addressRepository.getDefaultAddress()
        if (defaultAddress != null) {
            customerLatitude = defaultAddress.latitude
            customerLongitude = defaultAddress.longitude
        }
    }

    val filteredShops = remember(shops, searchText, selectedFilter) {
        shops.filter { shop ->
            val matchesSearch = shop.shopName.contains(searchText, ignoreCase = true)
            val matchesFilter = when (selectedFilter) {
                "Pickup & Delivery" -> shop.pickupDelivery
                "Walk-in Only" -> !shop.pickupDelivery
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // --- LAUNDRYGO HEADER ---
        LaundryGoHeader(
            navController = navController,
            searchText = searchText,
            onSearchChange = { searchText = it }
        )

        // --- FILTER CHIPS ROW ---
        FilterChipsRow(
            selectedFilter = selectedFilter,
            onFilterSelected = { selectedFilter = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Popular Laundry Shops",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = Color.Black,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        if (filteredShops.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No laundry shops found",
                    color = Color.Gray,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .imePadding(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(
                    items = filteredShops,
                    key = { it.id }
                ) { shop ->
                    LaundryGoShopCard(
                        shop = shop,
                        customerLatitude = customerLatitude,
                        customerLongitude = customerLongitude,
                        onClick = {
                            navController.navigate("customer_shop/${shop.id}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LaundryGoHeader(
    navController: NavController,
    searchText: String,
    onSearchChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PrimaryBlue)
            .padding(top = 12.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.laundrygo_logo),
                contentDescription = null,
                modifier = Modifier
                    .height(38.dp)
                    .weight(1f),
                alignment = Alignment.CenterStart,
                contentScale = ContentScale.Fit
            )

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = Color.White,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { navController.navigate("notifications") }
                )
                Icon(
                    imageVector = Icons.Default.ChatBubbleOutline,
                    contentDescription = "Chats",
                    tint = Color.White,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { navController.navigate("chats") }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        TextField(
            value = searchText,
            onValueChange = onSearchChange,
            placeholder = { Text("What laundry service do you need?", color = Color.Gray, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedContainerColor = LightBg,
                unfocusedContainerColor = LightBg,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
    }
}

@Composable
fun FilterChipsRow(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.LightGray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.FilterList, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.DarkGray)
            }
        }

        val filters = listOf("All", "Pickup & Delivery", "Walk-in Only")
        items(filters) { filter ->
            val isSelected = selectedFilter == filter
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else Color.White,
                border = BorderStroke(1.dp, if (isSelected) PrimaryBlue else Color.LightGray),
                modifier = Modifier.clickable { onFilterSelected(filter) }
            ) {
                Text(
                    text = filter,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) PrimaryBlue else Color.DarkGray,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun LaundryGoShopCard(
    shop: Shop,
    customerLatitude: Double,
    customerLongitude: Double,
    onClick: () -> Unit
) {
    val formattedRating = String.format("%.1f", shop.rating)
    val distance = calculateDistance(customerLatitude, customerLongitude, shop.latitude, shop.longitude)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        verticalAlignment = Alignment.Top
    ) {
        // --- SQUIRCLE IMAGE THUMBNAIL ---
        Box(
            modifier = Modifier
                .size(105.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFF1F5F9))
        ) {
            if (shop.profileImageUrl.isNotEmpty()) {
                AsyncImage(
                    model = shop.profileImageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(R.drawable.laundrygo_logo),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        // --- DETAILS COLUMN ---
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = shop.shopName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Rating & Distance Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFB400),
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "$formattedRating (${shop.totalReviews})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.DarkGray
                )
                Text("•", fontSize = 12.sp, color = Color.Gray)
                Text(
                    text = distance,
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Pickup / Delivery Status Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ElectricBolt,
                    contentDescription = null,
                    tint = LaundryGoGreen,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (shop.pickupDelivery) "Free Pickup & Delivery" else "Walk-in Only",
                    color = Color.DarkGray,
                    fontSize = 12.sp
                )
            }

            // --- LAUNDRYGO BLUE PROMO BADGE ---
            if (shop.isPromoActive) {
                val formattedDiscount = if (shop.discountAmount % 1.0 == 0.0) {
                    shop.discountAmount.toInt().toString()
                } else {
                    shop.discountAmount.toString()
                }

                val promoDisplayText = when {
                    shop.discountAmount > 0 && shop.minLoads > 0 ->
                        "₱$formattedDiscount Off - Min. load ${shop.minLoads}"
                    shop.discountAmount > 0 ->
                        "₱$formattedDiscount Off"
                    shop.promoText.isNotBlank() ->
                        shop.promoText
                    else ->
                        "Promo Available"
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PrimaryBlue.copy(alpha = 0.1f),
                    border = BorderStroke(0.5.dp, PrimaryBlue.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalOffer,
                            contentDescription = "Promo Tag",
                            tint = PrimaryBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = promoDisplayText,
                            color = PrimaryBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

fun calculateDistance(
    customerLat: Double,
    customerLng: Double,
    shopLat: Double,
    shopLng: Double
): String {
    if (customerLat == 0.0 || customerLng == 0.0 || shopLat == 0.0 || shopLng == 0.0) {
        return "Distance unavailable"
    }

    val results = FloatArray(1)
    Location.distanceBetween(customerLat, customerLng, shopLat, shopLng, results)
    val meters = results[0]

    return if (meters < 1000) {
        "${meters.toInt()} m"
    } else {
        String.format("%.1f km", meters / 1000)
    }
}