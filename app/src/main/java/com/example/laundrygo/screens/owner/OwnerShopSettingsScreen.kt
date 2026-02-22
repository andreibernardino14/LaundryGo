package com.example.laundrygo.screens.owner

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.laundrygo.R

private val PrimaryBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF4F6F8)

@Composable
fun OwnerShopSettingsScreen(navController: NavController) {

    var maxKilo by remember { mutableStateOf("30") }
    var wash by remember { mutableStateOf("70") }
    var dry by remember { mutableStateOf("70") }
    var fold by remember { mutableStateOf("30") }
    var full by remember { mutableStateOf("170") }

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
                    Icon(Icons.AutoMirrored.Filled.Chat, null, tint = Color.White)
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
                        fontWeight = FontWeight.Bold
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
                    DashboardIcon(Icons.Default.BarChart) {
                        navController.navigate("owner_dashboard")
                    }
                    DashboardIcon(Icons.AutoMirrored.Filled.List) {
                        navController.navigate("owner_orders")
                    }
                    DashboardIcon(Icons.Default.Inventory2) {
                        navController.navigate("owner_inventory")
                    }
                    DashboardIcon(Icons.AutoMirrored.Filled.ShowChart) {
                        navController.navigate("owner_reports")
                    }
                    DashboardIcon(Icons.Default.Settings) {}
                }
            }

            LazyColumn(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Shop Settings", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            SettingField("Maximum Kilo Capacity", maxKilo) { maxKilo = it }
                            SettingField("Wash / Load", wash) { wash = it }
                            SettingField("Dry / Load", dry) { dry = it }
                            SettingField("Fold / Load", fold) { fold = it }
                            SettingField("Full Service", full) { full = it }
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {},
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text("+ Add New Service")
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
fun SettingField(label: String, value: String, onChange: (String) -> Unit) {
    Column {
        Text(label, fontSize = 13.sp)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}
