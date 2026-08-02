package com.example.laundrygo.screens.owner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.laundrygo.R
import com.example.laundrygo.viewmodel.ShopViewModel
import com.example.laundrygo.viewmodel.OwnerDashboardViewModel
import com.example.laundrygo.data.model.SalesData
import com.example.laundrygo.data.repository.AnalyticsRepository
import com.google.firebase.auth.FirebaseAuth
import java.text.NumberFormat
import java.util.Locale

private val BrandBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF2F4F7)

@Composable
fun OwnerDashboardScreen(
    navController: NavController,
    shopViewModel: ShopViewModel = viewModel(),
    analyticsViewModel: OwnerDashboardViewModel = viewModel()
) {

    val ownerId = FirebaseAuth.getInstance().currentUser?.uid ?: return

    val shop by shopViewModel.shop
    val analytics by analyticsViewModel.analytics

    var selectedTab by remember { mutableIntStateOf(0) }

    var dailySales by remember { mutableStateOf<List<SalesData>>(emptyList()) }
    var weeklySales by remember { mutableStateOf<List<SalesData>>(emptyList()) }
    var monthlySales by remember { mutableStateOf<List<SalesData>>(emptyList()) }

    LaunchedEffect(ownerId) {

        shopViewModel.loadShop(ownerId)

        analyticsViewModel.loadAnalytics(ownerId)

        val repo = AnalyticsRepository()

        repo.getSalesPerDay(ownerId) {
            dailySales = it
        }

        repo.getSalesPerWeek(ownerId) {
            weeklySales = it
        }

        repo.getSalesPerMonth(ownerId) {
            monthlySales = it
        }
    }

    val pesoFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "PH"))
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
                    text = shop?.shopName?.takeIf { it.isNotBlank() }
                        ?: "SHOP DASHBOARD",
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
                    selectedTab = 0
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

                DashboardTab(Icons.Default.Settings, selectedTab == 4) {
                    navController.navigate("owner_settings")
                }
            }
        }

        /* ================= CONTENT ================= */

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 360.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

                    StatCard(
                        "Total Services",
                        analytics.totalServices.toString(),
                        Modifier.weight(1f)
                    )

                    StatCard(
                        "Revenue",
                        pesoFormatter.format(analytics.revenue),
                        Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

                    StatCard(
                        "Active Customers",
                        analytics.activeCustomers.toString(),
                        Modifier.weight(1f)
                    )

                    StatCard(
                        "Completed Services",
                        analytics.completedServices.toString(),
                        Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    "Sales Overview",
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {

                        SalesGraph(
                            daily = dailySales,
                            weekly = weeklySales,
                            monthly = monthlySales
                        )
                    }
                }

                Spacer(modifier = Modifier.height(50.dp))
            }
        }
    }
}

@Composable
fun DashboardTab(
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
fun StatCard(title: String, value: String, modifier: Modifier) {

    Card(
        modifier = modifier.height(115.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Text(title, fontSize = 14.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(6.dp))

            Text(value, fontSize = 22.sp)
        }
    }
}