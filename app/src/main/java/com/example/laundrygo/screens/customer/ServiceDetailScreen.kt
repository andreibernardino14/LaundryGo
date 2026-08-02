package com.example.laundrygo.screens.customer

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

private val PrimaryBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF4F6F8)

@Composable
fun ServiceDetailScreen(
    navController: NavController,
    shopId: String,
    serviceName: String,
    price: String,
    orderType: String
) {

    var bags by remember { mutableStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {

        /* ================= HEADER ================= */

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryBlue)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color.White, CircleShape)
                        .clickable { navController.popBackStack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = null,
                        tint = PrimaryBlue
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    "Service Details",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Your Time Matters, Let Us Do the Laundry!",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                lineHeight = 24.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {

            /* ================= SERVICE CARD ================= */

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {

                Column(modifier = Modifier.padding(18.dp)) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        Text(
                            serviceName,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )

                        Text(
                            "₱$price per load",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        "Each load can handle up to 8kg of laundry.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Text(
                        "The shop will weigh your laundry and determine the final loads.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            /* ================= BAG SELECTOR ================= */

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {

                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        "How many laundry bags will you send?",
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        IconButton(
                            onClick = { if (bags > 1) bags-- },
                            modifier = Modifier.background(
                                PrimaryBlue.copy(alpha = 0.1f),
                                CircleShape
                            )
                        ) {
                            Icon(Icons.Default.Remove, null, tint = PrimaryBlue)
                        }

                        Text(
                            if (bags == 1) "1 Bag" else "$bags Bags",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = { bags++ },
                            modifier = Modifier.background(
                                PrimaryBlue.copy(alpha = 0.1f),
                                CircleShape
                            )
                        ) {
                            Icon(Icons.Default.Add, null, tint = PrimaryBlue)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            /* ================= INFO CARD ================= */

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {

                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.Info,
                        null,
                        tint = PrimaryBlue
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        "Final price will depend on the actual weight measured by the shop.",
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        /* ================= CHECKOUT BUTTON ================= */

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {

            Button(
                onClick = {

                    val encodedServiceName = Uri.encode(serviceName)
                    val encodedPrice = Uri.encode(price)
                    val encodedType = Uri.encode(orderType)

                    navController.navigate(
                        "checkout/$shopId/$encodedServiceName/$encodedPrice/$encodedType/$bags"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Proceed to Checkout")
            }
        }
    }
}