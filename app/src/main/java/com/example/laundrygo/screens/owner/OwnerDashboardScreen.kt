package com.example.laundrygo.screens.owner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.laundrygo.R

private val PrimaryBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF4F6F8)

@Composable
fun OwnerDashboardScreen(
    navController: NavController
) {

    Scaffold(containerColor = ScreenBg) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .background(PrimaryBlue)
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, end = 20.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Icon(Icons.Default.Notifications, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(18.dp))
                    Icon(Icons.Default.Chat, null, tint = Color.White)
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Image(
                        painter = painterResource(R.drawable.laundrygo_logo),
                        contentDescription = null,
                        modifier = Modifier.height(96.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "SHOP DASHBOARD",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .offset(y = (-36).dp),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {

                    DashboardIcon(Icons.Default.BarChart) { }

                    DashboardIcon(Icons.Default.List) {
                        navController.navigate("owner_orders")
                    }

                    DashboardIcon(Icons.Default.Inventory2) { }
                    DashboardIcon(Icons.Default.ShowChart) { }
                    DashboardIcon(Icons.Default.Settings) { }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Total Orders",
                        value = "687"
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Revenue",
                        value = "₱82,440"
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Active Customers",
                        value = "36"
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Avg Order Value",
                        value = "₱120"
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                DashboardDropdown("Last 7 Days")
                Spacer(modifier = Modifier.height(12.dp))
                DashboardDropdown("All Branches")
            }
        }
    }
}


@Composable
fun DashboardIcon(
    icon: ImageVector,
    onClick: () -> Unit
) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = Color.DarkGray,
        modifier = Modifier
            .size(26.dp)
            .clickable { onClick() }
    )
}

@Composable
fun StatCard(
    modifier: Modifier,
    title: String,
    value: String
) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, fontSize = 13.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DashboardDropdown(label: String) {
    Card(
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontWeight = FontWeight.Medium)
            Icon(Icons.Default.KeyboardArrowDown, null)
        }
    }
}
