package com.example.laundrygo.screens.customer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
fun UserManualScreen(navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {

        // 🔷 HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryBlue)
                .statusBarsPadding()
                .padding(bottom = 24.dp)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Spacer(Modifier.height(8.dp))

                // back button aligned left
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                }

                // CENTERED BIG LOGO
                Image(
                    painter = painterResource(R.drawable.laundrygo_logo),
                    contentDescription = null,
                    modifier = Modifier.height(48.dp) // 🔥 bigger logo
                )

                Spacer(Modifier.height(10.dp))

                // CENTERED TITLE
                Text(
                    "User Manual",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 🔽 CONTENT
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {

            ManualSection(
                title = "Booking",
                content = """
1. Tap Schedule Pickup on the Home screen.
2. Choose your service.
3. Select pickup and delivery time.
4. Enter your address.
5. Confirm order — you're done!
                """.trimIndent()
            )

            ManualSection(
                title = "Track My Order",
                content = """
• Open the app and go to My Orders.
• Check your order status anytime:
   - Pending Pickup
   - In Cleaning
   - Out for Delivery
   - Delivered
                """.trimIndent()
            )

            ManualSection(
                title = "Payments",
                content = """
• Go to Orders → To Pay.
• Tap Pay Now.
• Choose payment method.
• Confirm payment.
                """.trimIndent()
            )

            ManualSection(
                title = "Chat with Laundry Shop",
                content = """
• Open Chats from the Home screen.
• Select the laundry shop.
• Send messages for updates or requests.
                """.trimIndent()
            )

            ManualSection(
                title = "Manage My Account",
                content = """
• Edit profile and contact details.
• Update delivery addresses.
• Manage notification preferences.
                """.trimIndent()
            )

            ManualSection(
                title = "After Order Completion",
                content = """
• Tap Rate to leave feedback.
• Tap Order Again to reorder quickly.
                """.trimIndent()
            )
        }
    }
}

@Composable
fun ManualSection(title: String, content: String) {

    Column {

        Text(
            title,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color.Black
        )

        Spacer(Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Text(
                text = content,
                fontSize = 14.sp,
                color = Color.DarkGray,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}