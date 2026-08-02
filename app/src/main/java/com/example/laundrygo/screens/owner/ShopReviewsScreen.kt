package com.example.laundrygo.screens.owner

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.laundrygo.R
import com.example.laundrygo.data.model.Review
import com.example.laundrygo.data.repository.ReviewRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BrandBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF2F4F7)
private val StarGold = Color(0xFFFFB800)

@Composable
fun ShopReviewsScreen(navController: NavController) {

    val repository = remember { ReviewRepository() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var reviews by remember { mutableStateOf<List<Review>>(emptyList()) }
    var selectedReviewForReply by remember { mutableStateOf<Review?>(null) }
    var replyInputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    // Tab Index: 0 = Overview, 1 = Orders, 2 = Inventory, 3 = Reviews (Selected), 4 = Settings
    var selectedTab by remember { mutableIntStateOf(3) }

    /* ================= REAL-TIME LISTENER ================= */
    DisposableEffect(Unit) {
        val listener = repository.listenToShopReviews { fetchedReviews ->
            reviews = fetchedReviews
            isLoading = false
        }
        onDispose { listener?.remove() }
    }

    val avgRating = if (reviews.isNotEmpty()) reviews.map { it.overallRating }.average().toFloat() else 0f
    val totalReviews = reviews.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {

        /* ================= HEADER (EXACT MATCH) ================= */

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
                        .clickable { navController.navigate("owner_notifications") }
                )

                Spacer(modifier = Modifier.width(24.dp))

                Icon(
                    Icons.Default.ChatBubbleOutline,
                    null,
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
                    text = "CUSTOMER REVIEWS",
                    color = Color.White,
                    fontSize = 24.sp
                )
            }
        }

        /* ================= NAV BAR (EXACT MATCH) ================= */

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

                ReviewsTab(Icons.Default.BarChart, selectedTab == 0) {
                    navController.navigate("owner_dashboard")
                }

                ReviewsTab(Icons.Default.DeliveryDining, selectedTab == 1) {
                    navController.navigate("owner_orders")
                }

                ReviewsTab(Icons.Default.Inventory2, selectedTab == 2) {
                    navController.navigate("owner_inventory")
                }

                ReviewsTab(Icons.Default.Star, selectedTab == 3) {
                    selectedTab = 3
                }

                ReviewsTab(Icons.Default.Settings, selectedTab == 4) {
                    navController.navigate("owner_settings")
                }
            }
        }

        /* ================= CONTENT (EXACT MATCH PADDING) ================= */

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 360.dp)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            /* RATING SUMMARY CARD */
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format(Locale.getDefault(), "%.1f", avgRating),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            ReviewRatingBar(rating = avgRating.toInt())
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$totalReviews Total Review${if (totalReviews > 1) "s" else ""}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (star in 5 downTo 1) {
                                val count = reviews.count { it.overallRating == star }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("$star ★", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    LinearProgressIndicator(
                                        progress = { if (totalReviews > 0) count.toFloat() / totalReviews else 0f },
                                        modifier = Modifier
                                            .width(90.dp)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = StarGold,
                                        trackColor = Color(0xFFEFEFEF)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Recent Customer Feedbacks",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            /* REVIEWS LIST ITEMS */
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BrandBlue)
                    }
                }
            } else if (reviews.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No customer reviews yet.",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                items(reviews, key = { it.id }) { review ->
                    val formattedDate = remember(review.createdAt) {
                        if (review.createdAt > 0) {
                            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(review.createdAt))
                        } else ""
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {

                            /* Customer Header */
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!review.customerImage.isNullOrBlank()) {
                                    AsyncImage(
                                        model = review.customerImage,
                                        contentDescription = "Customer Photo",
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape),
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
                                        text = review.customerName.ifBlank { "Anonymous Customer" },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color.Black
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    ReviewRatingBar(rating = review.overallRating)
                                }

                                Text(
                                    text = formattedDate,
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = review.reviewText.ifBlank { "No detailed written feedback provided." },
                                fontSize = 14.sp,
                                color = Color(0xFF333333),
                                lineHeight = 18.sp
                            )

                            /* Owner Reply */
                            if (!review.ownerReply.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF0F7FF), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        if (!review.ownerImage.isNullOrBlank()) {
                                            AsyncImage(
                                                model = review.ownerImage,
                                                contentDescription = "Owner Photo",
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(BrandBlue),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Store,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column {
                                            Text(
                                                text = "Store Owner Response",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandBlue
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = review.ownerReply,
                                                fontSize = 13.sp,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        selectedReviewForReply = review
                                        replyInputText = ""
                                    },
                                    modifier = Modifier.align(Alignment.End),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandBlue)
                                ) {
                                    Text("Reply", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(50.dp)) }
        }
    }

    /* ================= REPLY DIALOG ================= */
    if (selectedReviewForReply != null) {
        AlertDialog(
            onDismissRequest = { selectedReviewForReply = null },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            title = {
                Text(
                    text = "Reply to ${selectedReviewForReply?.customerName}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            },
            text = {
                OutlinedTextField(
                    value = replyInputText,
                    onValueChange = { replyInputText = it },
                    placeholder = { Text("Type your response to customer...") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (replyInputText.isNotBlank()) {
                            scope.launch {
                                val success = repository.replyToReview(selectedReviewForReply!!.id, replyInputText)
                                if (success) {
                                    Toast.makeText(context, "Reply submitted successfully!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Failed to submit reply.", Toast.LENGTH_SHORT).show()
                                }
                                selectedReviewForReply = null
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Submit Reply", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedReviewForReply = null }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

/* ================= EXACT MATCH TAB FUNCTION ================= */

@Composable
fun ReviewsTab(
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .background(
                if (selected) Color(0xFFD6E8F5) else Color.Transparent,
                CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) BrandBlue else Color.Gray,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun ReviewRatingBar(rating: Int) {
    Row {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = null,
                tint = StarGold,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}