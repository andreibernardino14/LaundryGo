package com.example.laundrygo.screens.customer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.laundrygo.R

private val PrimaryBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF5F5F5)

@Composable
fun CustomerProfileScreen(
    navController: NavController
) {
    Scaffold(
        bottomBar = {
            CustomerBottomBar(
                navController = navController,
                selected = "profile"
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenBg)
                .padding(padding)
        ) {

            /* ---------- HEADER ---------- */
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryBlue)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Andrei Bernardino",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            SectionTitle("My Orders")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OrderStatusItem(Icons.Default.Payment, "To Pay")
                OrderStatusItem(Icons.Default.ShoppingBag, "Pickup")
                OrderStatusItem(Icons.Default.LocalShipping, "Delivery")
                OrderStatusItem(Icons.Default.Inventory, "Ready")
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionTitle("Support")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                SupportItem(Icons.Default.Refresh, "Rewash / Refund")
                SupportItem(Icons.AutoMirrored.Filled.MenuBook, "User Manual")
            }

            Spacer(modifier = Modifier.height(24.dp))

            SectionTitle("You May Also Like")

            val suggestions = listOf(
                ShopSuggestion("Washabi", R.drawable.washabi),
                ShopSuggestion("Star Wash", R.drawable.starwash),
                ShopSuggestion("Mr. Laundry", R.drawable.mrlaundry),
                ShopSuggestion("Raindrops Laundry", R.drawable.raindrops)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(suggestions) { shop ->
                    ShopCard(shop)
                }
            }
        }
    }
}


@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
fun OrderStatusItem(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = PrimaryBlue)
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun SupportItem(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = PrimaryBlue)
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun ShopCard(shop: ShopSuggestion) {
    Card(
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(shop.logo),
                contentDescription = null,
                modifier = Modifier.size(70.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = shop.name,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryBlue
            )
        }
    }
}


@Composable
fun CustomerBottomBar(
    navController: NavController,
    selected: String
) {
    NavigationBar {

        NavigationBarItem(
            selected = selected == "home",
            onClick = {
                navController.navigate("customer_home") {
                    popUpTo("customer_home") { inclusive = true }
                }
            },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") }
        )

        NavigationBarItem(
            selected = selected == "orders",
            onClick = { navController.navigate("my_orders") },
            icon = { Icon(Icons.Default.List, null) },
            label = { Text("Orders") }
        )

        NavigationBarItem(
            selected = selected == "profile",
            onClick = { navController.navigate("customer_profile") },
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text("Profile") }
        )
    }
}



data class ShopSuggestion(
    val name: String,
    val logo: Int
)
