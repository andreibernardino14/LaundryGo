package com.example.laundrygo.screens.owner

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
fun OwnerChatsScreen(navController: NavController) {

    val ownerId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val repository = remember { ChatRepository() }
    val db = FirebaseFirestore.getInstance()

    var chats by remember { mutableStateOf<List<ChatConversation>>(emptyList()) }
    var searchText by remember { mutableStateOf("") }

    LaunchedEffect(ownerId) {

        repository.listenToChats(
            userId = ownerId,
            isCustomer = false
        ) {
            chats = it
        }
    }

    val filteredChats = chats.filter {

        val name = it.customerName.ifBlank { "Customer" }

        name.contains(searchText, true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryBlue)
                .padding(top = 48.dp, bottom = 24.dp, start = 20.dp, end = 20.dp)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Icon(
                    Icons.Default.ArrowBack,
                    null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(26.dp)
                        .clickable { navController.popBackStack() }
                )

                Spacer(Modifier.width(16.dp))

                Text(
                    "Chats",
                    color = Color.White,
                    fontSize = 22.sp
                )
            }

            Spacer(Modifier.height(18.dp))

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                placeholder = { Text("Search chats") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        if (filteredChats.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    "No conversations yet",
                    color = Color.Gray
                )
            }

        } else {

            LazyColumn {

                items(filteredChats) { chat ->

                    var customerName by remember { mutableStateOf(chat.customerName) }
                    var customerProfile by remember { mutableStateOf("") }

                    LaunchedEffect(chat.customerId) {

                        db.collection("users")
                            .document(chat.customerId)
                            .get()
                            .addOnSuccessListener {

                                customerName =
                                    it.getString("name") ?: chat.customerName

                                customerProfile =
                                    it.getString("profileImage") ?: ""
                            }
                    }

                    val time = chat.lastMessageTimestamp?.toDate()?.let {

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

                                val encoded =
                                    Uri.encode(customerName)

                                navController.navigate(
                                    "owner_chat/${chat.customerId}/$encoded"
                                )
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        AsyncImage(
                            model =
                                if (customerProfile.isNotEmpty())
                                    customerProfile
                                else
                                    R.drawable.default_profile,
                            contentDescription = null,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column(Modifier.weight(1f)) {

                            Text(
                                customerName,
                                fontSize = 17.sp
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                chat.lastMessage,
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }

                        Text(
                            time,
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }

                    Divider()
                }
            }
        }
    }
}