package com.example.laundrygo.screens.owner

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.laundrygo.R
import com.example.laundrygo.viewmodel.ShopViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val BrandBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF2F4F7)

@Composable
fun OwnerShopSettingsScreen(
    navController: NavController,
    viewModel: ShopViewModel = viewModel()
) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val ownerId = auth.currentUser?.uid ?: return

    val shop by viewModel.shop
    val isLoading by viewModel.isLoading

    var maxKilo by remember { mutableStateOf("30") }
    var washPrice by remember { mutableStateOf("") }
    var dryPrice by remember { mutableStateOf("") }
    var foldPrice by remember { mutableStateOf("") }
    var fullServicePrice by remember { mutableStateOf("") }

    var walkIn by remember { mutableStateOf(true) }
    var pickupDelivery by remember { mutableStateOf(false) }

    // --- PROMO STATE VARIABLES (PER LOADS) ---
    var discountAmount by remember { mutableStateOf("") }
    var minLoads by remember { mutableStateOf("") }
    var isPromoActive by remember { mutableStateOf(false) }
    var isSavingPromo by remember { mutableStateOf(false) }

    var selectedTab by remember { mutableIntStateOf(4) }

    val profilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.uploadPhoto(ownerId, it) }
    }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.uploadCoverPhoto(ownerId, it) }
    }

    LaunchedEffect(Unit) {
        viewModel.loadShop(ownerId)
    }

    LaunchedEffect(shop) {
        shop?.let {
            maxKilo = it.maxKilo
            washPrice = it.washPrice
            dryPrice = it.dryPrice
            foldPrice = it.foldPrice
            fullServicePrice = it.fullServicePrice

            walkIn = it.walkIn
            pickupDelivery = it.pickupDelivery

            // I-load ang Promo data (Discount & Minimum Loads)
            discountAmount = if (it.discountAmount > 0) it.discountAmount.toInt().toString() else ""
            minLoads = if (it.minLoads > 0) it.minLoads.toString() else ""
            isPromoActive = it.isPromoActive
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
                    "SHOP SETTINGS",
                    color = Color.White,
                    fontSize = 24.sp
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

                DashboardTab(Icons.Default.DeliveryDining, selectedTab == 1) {
                    navController.navigate("owner_orders")
                }

                DashboardTab(Icons.Default.Inventory2, selectedTab == 2) {
                    navController.navigate("owner_inventory")
                }

                DashboardTab(Icons.Default.Star, selectedTab == 3) {
                    navController.navigate("shop_reviews")
                }

                DashboardTab(Icons.Default.Settings, selectedTab == 4) {}
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 360.dp)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {

                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {

                    Column(modifier = Modifier.padding(20.dp)) {

                        Text("Shop Cover Photo", fontSize = 16.sp)

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { coverPicker.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {

                            if (shop?.coverImageUrl?.isNotEmpty() == true) {

                                AsyncImage(
                                    model = shop?.coverImageUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                            } else {

                                Icon(
                                    Icons.Default.CameraAlt,
                                    null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text("Shop Profile Photo", fontSize = 16.sp)

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clickable { profilePicker.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {

                            if (shop?.profileImageUrl?.isNotEmpty() == true) {

                                AsyncImage(
                                    model = shop?.profileImageUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )

                            } else {

                                Icon(
                                    Icons.Default.CameraAlt,
                                    null,
                                    modifier = Modifier.size(40.dp),
                                    tint = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = maxKilo,
                            onValueChange = { maxKilo = it },
                            label = { Text("Maximum Kilo Capacity") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Text("Service Prices", fontSize = 16.sp)

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = washPrice,
                            onValueChange = { washPrice = it },
                            label = { Text("Wash / Load Price") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = dryPrice,
                            onValueChange = { dryPrice = it },
                            label = { Text("Dry / Load Price") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = foldPrice,
                            onValueChange = { foldPrice = it },
                            label = { Text("Fold / Load Price") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = fullServicePrice,
                            onValueChange = { fullServicePrice = it },
                            label = { Text("Full Service Price") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Text("Service Availability", fontSize = 16.sp)

                        Row(verticalAlignment = Alignment.CenterVertically) {

                            Checkbox(
                                checked = walkIn,
                                onCheckedChange = { walkIn = it }
                            )

                            Text("Walk-in Service")
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {

                            Checkbox(
                                checked = pickupDelivery,
                                onCheckedChange = { pickupDelivery = it }
                            )

                            Text("Pickup & Delivery")
                        }

                        /* ========================================================= */
                        /* -------------- PROMO / DISCOUNT SECTION ----------------- */
                        /* ========================================================= */
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                        Text(
                            text = "🏷️ Manage Store Promo",
                            fontSize = 16.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = Color.Black
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Enable Promo Discount", fontSize = 14.sp)
                            Switch(
                                checked = isPromoActive,
                                onCheckedChange = { isPromoActive = it }
                            )
                        }

                        if (isPromoActive) {
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = discountAmount,
                                onValueChange = { discountAmount = it },
                                label = { Text("Discount Amount (₱) - e.g. 20") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = minLoads,
                                onValueChange = { minLoads = it },
                                label = { Text("Minimum Loads required - e.g. 5") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                // 1. Save Base Settings (Phone number comes from sign up data)
                                viewModel.saveShopSettings(
                                    ownerId,
                                    shop?.phoneNumber ?: "",
                                    maxKilo,
                                    washPrice,
                                    dryPrice,
                                    foldPrice,
                                    fullServicePrice,
                                    walkIn,
                                    pickupDelivery
                                )

                                // 2. Save Promo Settings to Firestore
                                isSavingPromo = true
                                val promoData = hashMapOf<String, Any>(
                                    "discountAmount" to (discountAmount.toDoubleOrNull() ?: 0.0),
                                    "minLoads" to (minLoads.toIntOrNull() ?: 0),
                                    "isPromoActive" to isPromoActive
                                )

                                db.collection("shops").document(ownerId)
                                    .update(promoData)
                                    .addOnSuccessListener {
                                        isSavingPromo = false
                                        Toast.makeText(context, "Settings & Promo updated successfully!", Toast.LENGTH_SHORT).show()
                                    }
                                    .addOnFailureListener {
                                        isSavingPromo = false
                                    }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandBlue
                            ),
                            enabled = !isLoading && !isSavingPromo
                        ) {

                            Text(
                                if (isLoading || isSavingPromo) "Saving..."
                                else "Save Settings"
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                navController.navigate("archived_orders")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandBlue
                            )
                        ) {

                            Icon(
                                Icons.Default.Archive,
                                contentDescription = null
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text("Archived Orders")
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedButton(
                            onClick = {

                                auth.signOut()

                                navController.navigate("role_selection") {
                                    popUpTo(0)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.Red
                            )
                        ) {
                            Text("Logout")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}