package com.example.laundrygo.screens.customer

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.laundrygo.R
import com.example.laundrygo.data.model.ChatConversation
import com.example.laundrygo.data.repository.ChatRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

private val PrimaryBlue = Color(0xFF0795D9)

@Composable
fun ChatsScreen(
    navController: NavController
) {

    val customerId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    val chatRepository = remember { ChatRepository() }
    val db = FirebaseFirestore.getInstance()

    var chats by remember { mutableStateOf<List<ChatConversation>>(emptyList()) }
    var searchText by remember { mutableStateOf("") }

    /* ================= LOAD CHAT LIST ================= */

    LaunchedEffect(customerId) {

        if (customerId.isNotBlank()) {

            chatRepository.listenToChats(
                userId = customerId,
                isCustomer = true
            ) { chatList ->

                chats = chatList
            }
        }
    }

    /* ================= SEARCH FILTER ================= */

    val filteredChats = chats.filter {

        val name = it.shopName.ifBlank { "Laundry Shop" }

        name.contains(searchText, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {

        /* ================= HEADER ================= */

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryBlue)
                .padding(top = 48.dp, bottom = 24.dp, start = 20.dp, end = 20.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { navController.popBackStack() }
                )

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "Chats",
                    color = Color.White,
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                placeholder = { Text("Search chats") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        /* ================= CHAT LIST ================= */

        if (filteredChats.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "No conversations yet",
                    color = Color.Gray
                )
            }

        } else {

            LazyColumn {

                items(filteredChats) { chat ->

                    var shopName by remember { mutableStateOf(chat.shopName) }
                    var shopProfile by remember { mutableStateOf("") }

                    /* ================= LOAD SHOP INFO ================= */

                    LaunchedEffect(chat.ownerId) {

                        db.collection("shops")
                            .document(chat.ownerId)
                            .get()
                            .addOnSuccessListener {

                                shopName =
                                    it.getString("shopName") ?: chat.shopName

                                shopProfile =
                                    it.getString("profileImageUrl") ?: ""
                            }
                    }

                    val formattedTime = chat.lastMessageTimestamp?.toDate()?.let {

                        SimpleDateFormat(
                            "MMM dd",
                            Locale.getDefault()
                        ).format(it)

                    } ?: ""

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .clickable {

                                val encodedName =
                                    Uri.encode(shopName)

                                navController.navigate(
                                    "chat/${chat.ownerId}/$encodedName"
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        /* PROFILE IMAGE */

                        AsyncImage(
                            model =
                                if (shopProfile.isNotEmpty())
                                    shopProfile
                                else
                                    R.drawable.default_profile,
                            contentDescription = null,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = shopName,
                                fontSize = 17.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = chat.lastMessage,
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }

                        Text(
                            text = formattedTime,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Divider()
                }
            }
        }
    }
}