package com.example.laundrygo.screens.customer

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.laundrygo.R
import com.example.laundrygo.data.model.Review
import com.example.laundrygo.data.model.Shop
import com.example.laundrygo.data.repository.ReviewRepository
import com.example.laundrygo.data.repository.ShopRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PrimaryBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF4F6F8)
private val StarGold = Color(0xFFFFB800)

@Composable
fun CustomerShopScreen(
    navController: NavController,
    shopId: String
) {
    val shopRepository = remember { ShopRepository() }
    val reviewRepository = remember { ReviewRepository() }

    var shop by remember { mutableStateOf<Shop?>(null) }
    var reviews by remember { mutableStateOf<List<Review>>(emptyList()) }

    var showSheet by remember { mutableStateOf(false) }
    var selectedOrderType by remember { mutableStateOf("Walk-In") }
    var showAllReviews by remember { mutableStateOf(false) }

    DisposableEffect(shopId) {
        val shopListener = shopRepository.listenShopById(shopId) { shop = it }
        val reviewListener = reviewRepository.listenToShopReviews(shopId) { fetched ->
            reviews = fetched.sortedByDescending { r -> r.createdAt }
        }

        onDispose {
            shopListener?.remove()
            reviewListener?.remove()
        }
    }

    LaunchedEffect(shop) {
        shop?.let {
            when {
                it.walkIn && !it.pickupDelivery -> selectedOrderType = "Walk-In"
                !it.walkIn && it.pickupDelivery -> selectedOrderType = "Pickup/Delivery"
            }
        }
    }

    val displayedReviews = if (showAllReviews) reviews else reviews.take(2)
    val avgRating = if (reviews.isNotEmpty()) reviews.map { it.overallRating }.average().toFloat() else 0f
    val totalReviews = reviews.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {

            /* ================= 1. COVER & HEADER ================= */
            item {
                Box {
                    AsyncImage(
                        model = shop?.coverImageUrl?.ifEmpty { null } ?: R.drawable.starwashlaundry,
                        contentDescription = "Cover Image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentScale = ContentScale.Crop
                    )

                    // Back Button
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(16.dp)
                            .shadow(4.dp, CircleShape)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }

                    // Shop Floating Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 160.dp, start = 16.dp, end = 16.dp)
                            .shadow(6.dp, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = shop?.profileImageUrl?.ifEmpty { null } ?: R.drawable.starwashlaundry,
                                    contentDescription = "Shop Logo",
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFF0F0F0)),
                                    contentScale = ContentScale.Crop
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = shop?.shopName ?: "Loading...",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color.Black
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Text(
                                        text = shop?.address ?: "No address provided",
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = StarGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = String.format(Locale.getDefault(), "%.1f", avgRating),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "($totalReviews review${if (totalReviews > 1) "s" else ""})",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }

                            /* Service Mode Option Selector / Button */
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = Color(0xFFE8F4FB),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val walkIn = shop?.walkIn ?: true
                                        val pickup = shop?.pickupDelivery ?: false
                                        if (walkIn && pickup) {
                                            showSheet = true
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp, horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (selectedOrderType.contains("Pickup")) Icons.Default.DirectionsCar else Icons.Default.Storefront,
                                            contentDescription = null,
                                            tint = PrimaryBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Service Mode: $selectedOrderType",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = PrimaryBlue
                                        )
                                    }

                                    if ((shop?.walkIn == true) && (shop?.pickupDelivery == true)) {
                                        Text(
                                            text = "Change",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            /* ================= 2. SERVICES SECTION ================= */
            item {
                Spacer(modifier = Modifier.height(20.dp))

                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "Select Service",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ServiceCard(
                            title = "Wash / Load",
                            price = shop?.washPrice ?: "0",
                            icon = Icons.Default.LocalLaundryService,
                            shopId = shopId,
                            orderType = selectedOrderType,
                            navController = navController,
                            modifier = Modifier.weight(1f)
                        )

                        ServiceCard(
                            title = "Dry / Load",
                            price = shop?.dryPrice ?: "0",
                            icon = Icons.Default.DryCleaning,
                            shopId = shopId,
                            orderType = selectedOrderType,
                            navController = navController,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ServiceCard(
                            title = "Fold / Load",
                            price = shop?.foldPrice ?: "0",
                            icon = Icons.Default.Iron,
                            shopId = shopId,
                            orderType = selectedOrderType,
                            navController = navController,
                            modifier = Modifier.weight(1f)
                        )

                        ServiceCard(
                            title = "Full Service",
                            price = shop?.fullServicePrice ?: "0",
                            icon = Icons.Default.CleaningServices,
                            shopId = shopId,
                            orderType = selectedOrderType,
                            navController = navController,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            /* ================= 3. RATINGS & REVIEWS SECTION ================= */
            item {
                Spacer(modifier = Modifier.height(28.dp))

                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Customer Reviews",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray
                        )

                        if (reviews.size > 2) {
                            TextButton(onClick = { showAllReviews = !showAllReviews }) {
                                Text(
                                    text = if (showAllReviews) "Show Less" else "View All (${reviews.size})",
                                    color = PrimaryBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    /* Rating Breakdown Summary Card */
                    if (reviews.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = String.format(Locale.getDefault(), "%.1f", avgRating),
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    Row {
                                        for (i in 1..5) {
                                            Icon(
                                                imageVector = if (i <= avgRating.toInt()) Icons.Default.Star else Icons.Default.StarOutline,
                                                contentDescription = null,
                                                tint = StarGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "$totalReviews Ratings",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    for (star in 5 downTo 1) {
                                        val count = reviews.count { it.overallRating == star }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("$star ★", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            LinearProgressIndicator(
                                                progress = { if (totalReviews > 0) count.toFloat() / totalReviews else 0f },
                                                modifier = Modifier
                                                    .width(100.dp)
                                                    .height(5.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = StarGold,
                                                trackColor = Color(0xFFEFEFEF)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            if (reviews.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No reviews available yet for this shop.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(displayedReviews, key = { it.id }) { review ->
                    ReviewCard(review)
                }
            }
        }

        if (showSheet) {
            PickupBottomSheet(
                onSelect = {
                    selectedOrderType = it
                    showSheet = false
                },
                onDismiss = { showSheet = false }
            )
        }
    }
}

/* ================= SERVICE CARD ================= */

@Composable
fun ServiceCard(
    title: String,
    price: String,
    icon: ImageVector,
    shopId: String,
    orderType: String,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val safePrice = price.ifBlank { "0" }

    Card(
        modifier = modifier
            .height(140.dp)
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .clickable {
                val encodedTitle = Uri.encode(title)
                val encodedPrice = Uri.encode(safePrice)
                val encodedType = Uri.encode(orderType)

                navController.navigate(
                    "service_detail/$shopId/$encodedTitle/$encodedPrice/$encodedType"
                )
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFE8F4FB), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = title,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = Color.Black
            )

            Text(
                text = "₱$safePrice / load",
                color = PrimaryBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

/* ================= ENHANCED REVIEW CARD WITH PROFILE IMAGE FALLBACKS ================= */

@Composable
fun ReviewCard(review: Review) {
    val customerName = review.customerName.trim().ifEmpty { "Customer" }
    val formattedDate = remember(review.createdAt) {
        if (review.createdAt > 0) {
            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(review.createdAt))
        } else ""
    }

    // Tinitiyak na makukuha ang kahit anong image field na may value
    val customerPhotoUrl = remember(review) {
        review.customerImage?.takeIf { it.isNotBlank() }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .shadow(1.dp, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            /* Customer Header */
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (customerPhotoUrl != null) {
                    AsyncImage(
                        model = customerPhotoUrl,
                        contentDescription = "Customer Photo",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8ECEF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customerName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        for (i in 1..5) {
                            Icon(
                                imageVector = if (i <= review.overallRating) Icons.Default.Star else Icons.Default.StarOutline,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                if (formattedDate.isNotEmpty()) {
                    Text(
                        text = formattedDate,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            /* Written Review */
            if (review.reviewText.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = review.reviewText,
                    fontSize = 13.sp,
                    color = Color(0xFF333333),
                    lineHeight = 18.sp
                )
            }

            /* Owner Response Section */
            if (!review.ownerReply.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF0F7FF), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        if (!review.ownerImage.isNullOrBlank()) {
                            AsyncImage(
                                model = review.ownerImage,
                                contentDescription = "Owner Photo",
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Store,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "Store Response",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = review.ownerReply,
                                fontSize = 12.sp,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ================= PICKUP SHEET ================= */

@Composable
fun PickupBottomSheet(
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable { onDismiss() }
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color.White,
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                )
                .padding(24.dp)
        ) {
            Text(
                text = "Select Order Type",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = { onSelect("Pickup/Delivery") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue)
            ) {
                Text("Pickup / Delivery")
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { onSelect("Walk-In") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue)
            ) {
                Text("Walk-In")
            }
        }
    }
}