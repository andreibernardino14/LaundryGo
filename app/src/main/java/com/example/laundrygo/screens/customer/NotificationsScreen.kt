package com.example.laundrygo.screens.customer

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.laundrygo.viewmodel.NotificationViewModel
import com.google.firebase.auth.FirebaseAuth

private val PrimaryBlue = Color(0xFF0795D9)
private val LightBlueRow = Color(0xFFD9EEF9)

@Composable
fun NotificationsScreen(
    navController: NavController,
    viewModel: NotificationViewModel = viewModel()
) {

    val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val notifications by viewModel.notifications

    LaunchedEffect(Unit) {
        viewModel.loadNotifications(userId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {

        /* ---------- LARGE HEADER ---------- */

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryBlue)
                .padding(top = 64.dp, bottom = 32.dp, start = 24.dp, end = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                Icons.Default.ArrowBack,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(34.dp)
                    .clickable { navController.popBackStack() }
            )

            Spacer(modifier = Modifier.width(20.dp))

            Text(
                text = "Notifications",
                color = Color.White,
                fontSize = 26.sp
            )
        }

        /* ---------- LIST ---------- */

        LazyColumn {

            items(notifications) { item ->

                val background =
                    if (!item.isRead) LightBlueRow else Color.White

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(background)
                        .clickable {
                            viewModel.markAsRead(item.id)
                        }
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(42.dp),
                            tint = Color.Gray
                        )
                    }

                    Spacer(modifier = Modifier.width(18.dp))

                    Column(modifier = Modifier.weight(1f)) {

                        Text(
                            text = item.title,
                            fontSize = 18.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = item.message,
                            fontSize = 15.sp,
                            color = Color.DarkGray
                        )

                        item.timestamp?.toDate()?.let {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = it.toString().take(16),
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { },
            modifier = Modifier
                .padding(horizontal = 48.dp)
                .fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.LightGray
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "See previous notifications",
                color = Color.Black,
                fontSize = 14.sp
            )
        }
    }
}