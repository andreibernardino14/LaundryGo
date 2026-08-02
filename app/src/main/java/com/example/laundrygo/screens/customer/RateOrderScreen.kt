package com.example.laundrygo.screens.customer

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.laundrygo.data.repository.ReviewRepository
import com.example.laundrygo.viewmodel.OrderViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val PrimaryBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF4F6F8)
private val StarGold = Color(0xFFFFB800)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RateOrderScreen(
    navController: NavController,
    shopId: String,
    orderId: String,
    orderViewModel: OrderViewModel = viewModel()
) {
    val reviewRepository = remember { ReviewRepository() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()

    val userId = auth.currentUser?.uid ?: ""

    var userName by remember { mutableStateOf("Customer") }
    var userImage by remember { mutableStateOf("") }

    var shopName by remember { mutableStateOf("Laundry Shop") }
    var serviceName by remember { mutableStateOf("Laundry Service") }
    var totalPrice by remember { mutableStateOf("₱0") }

    var overallRating by remember { mutableIntStateOf(0) }
    var qualityRating by remember { mutableIntStateOf(0) }
    var deliveryRating by remember { mutableIntStateOf(0) }

    var reviewText by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    /* ================= LOAD CUSTOMER DETAILS ================= */
    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            try {
                val snapshot = firestore
                    .collection("users")
                    .document(userId)
                    .get()
                    .await()

                val nameFromDb = snapshot.getString("fullName")
                    ?: snapshot.getString("name")
                    ?: snapshot.getString("username")

                userName = nameFromDb?.trim()?.takeIf { it.isNotEmpty() } ?: "Customer"
                userImage = snapshot.getString("profileImageUrl")
                    ?: snapshot.getString("profileImage")
                            ?: ""

            } catch (e: Exception) {
                userName = "Customer"
            }
        }
    }

    /* ================= LOAD ORDER DATA ================= */
    LaunchedEffect(orderId) {
        try {
            /* TRY ACTIVE ORDER */
            var snapshot = firestore
                .collection("orders")
                .document(orderId)
                .get()
                .await()

            /* IF NOT FOUND, TRY ARCHIVE */
            if (!snapshot.exists()) {
                snapshot = firestore
                    .collection("archived_orders")
                    .document(orderId)
                    .get()
                    .await()
            }

            shopName = snapshot.getString("shopName") ?: "Laundry Shop"
            serviceName = snapshot.getString("serviceName") ?: "Laundry Service"

            val price = snapshot.getDouble("finalPrice")
                ?: snapshot.getLong("finalPrice")?.toDouble()
                ?: 0.0

            totalPrice = "₱${price.toInt()}"

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            /* ================= HEADER ================= */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryBlue)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Rate Your Experience",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                Spacer(modifier = Modifier.height(16.dp))

                /* ================= ORDER SUMMARY CARD ================= */
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE8F4FB)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Receipt,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = shopName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.Black
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = serviceName,
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }

                        Text(
                            text = totalPrice,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PrimaryBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                /* ================= RATING INPUT SECTION ================= */
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        // --- OVERALL RATING ---
                        Text(
                            text = "Overall Satisfaction",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = getRatingLabel(overallRating),
                            fontSize = 12.sp,
                            color = if (overallRating > 0) StarGold else Color.Gray,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        InteractiveStarRating(
                            rating = overallRating,
                            starSize = 38,
                            onRatingChanged = { overallRating = it }
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 16.dp),
                            color = Color(0xFFF0F0F0)
                        )

                        // --- SERVICE QUALITY ---
                        Text(
                            text = "Service Quality",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color.DarkGray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        InteractiveStarRating(
                            rating = qualityRating,
                            starSize = 28,
                            onRatingChanged = { qualityRating = it }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // --- DELIVERY SPEED ---
                        Text(
                            text = "Delivery / Processing Speed",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = Color.DarkGray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        InteractiveStarRating(
                            rating = deliveryRating,
                            starSize = 28,
                            onRatingChanged = { deliveryRating = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                /* ================= REVIEW TEXT FIELD ================= */
                Text(
                    text = "Write your feedback",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = reviewText,
                    onValueChange = { reviewText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .shadow(1.dp, RoundedCornerShape(14.dp)),
                    placeholder = {
                        Text(
                            "Tell us more about the cleanliness, smell, or speed...",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color(0xFFE0E0E0)
                    )
                )

                Spacer(modifier = Modifier.height(28.dp))

                /* ================= SUBMIT BUTTON ================= */
                Button(
                    onClick = {
                        if (overallRating == 0) {
                            Toast.makeText(
                                context,
                                "Please select an overall rating star",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }

                        isSubmitting = true

                        scope.launch {
                            val success = reviewRepository.submitReview(
                                shopId = shopId,
                                orderId = orderId,
                                userName = userName,
                                userImage = userImage,
                                overallRating = overallRating,
                                qualityRating = qualityRating,
                                deliveryRating = deliveryRating,
                                reviewText = reviewText
                            )

                            isSubmitting = false

                            if (success) {
                                orderViewModel.archiveAfterRating(orderId)

                                Toast.makeText(
                                    context,
                                    "Thank you for your review!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                navController.popBackStack()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Failed to submit review. Try again.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(4.dp, RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue
                    )
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Submitting...", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    } else {
                        Text(
                            text = "Submit Review",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

/* ================= INTERACTIVE STAR RATING ================= */

@Composable
fun InteractiveStarRating(
    rating: Int,
    starSize: Int = 30,
    onRatingChanged: (Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..5) {
            IconButton(
                onClick = { onRatingChanged(i) },
                modifier = Modifier.size((starSize + 10).dp)
            ) {
                Icon(
                    imageVector = if (i <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = "Star $i",
                    tint = if (i <= rating) StarGold else Color(0xFFC0C0C0),
                    modifier = Modifier.size(starSize.dp)
                )
            }
        }
    }
}

private fun getRatingLabel(rating: Int): String {
    return when (rating) {
        1 -> "Poor 😞"
        2 -> "Fair 😐"
        3 -> "Good 🙂"
        4 -> "Very Good 😊"
        5 -> "Excellent! 🌟"
        else -> "Tap a star to rate"
    }
}