package com.example.laundrygo.screens.owner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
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
import com.example.laundrygo.components.ChatMessageBubble
import com.example.laundrygo.data.model.ChatMessage
import com.example.laundrygo.data.repository.ChatRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val PrimaryBlue = Color(0xFF0795D9)

@Composable
fun OwnerChatDetailedScreen(
    navController: NavController,
    customerId: String,
    customerName: String
) {

    val ownerId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val repo = remember { ChatRepository() }
    val db = FirebaseFirestore.getInstance()

    var displayName by remember { mutableStateOf(customerName) }
    var customerProfile by remember { mutableStateOf("") }

    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var messageText by remember { mutableStateOf("") }

    val listState = rememberLazyListState()

    /* LOAD CUSTOMER DATA */

    LaunchedEffect(customerId) {

        db.collection("users")
            .document(customerId)
            .get()
            .addOnSuccessListener {

                displayName =
                    it.getString("fullName") ?: customerName

                customerProfile =
                    it.getString("profileImage") ?: ""
            }
    }

    val conversationId =
        if (ownerId < customerId)
            "${ownerId}_${customerId}"
        else
            "${customerId}_${ownerId}"

    /* LISTEN TO MESSAGES */

    LaunchedEffect(conversationId) {

        repo.listenToMessages(conversationId) {
            messages = it
        }

        repo.markConversationAsRead(
            conversationId,
            false
        )
    }

    /* AUTO SCROLL */

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty())
            listState.animateScrollToItem(messages.lastIndex)
    }

    Scaffold(

        bottomBar = {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(12.dp)
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = {
                        Text("Type a message...")
                    },
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {

                        val text = messageText.trim()

                        if (text.isNotEmpty()) {

                            repo.sendMessage(
                                customerId,
                                ownerId,
                                ownerId,
                                text
                            )

                            messageText = ""
                        }
                    }
                ) {

                    Icon(
                        Icons.Default.Send,
                        "",
                        tint = PrimaryBlue
                    )
                }
            }
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F6F9))
                .padding(padding)
        ) {

            /* HEADER */

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryBlue)
                    .statusBarsPadding()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = { navController.popBackStack() }
                ) {
                    Icon(Icons.Default.ArrowBack, "", tint = Color.White)
                }

                AsyncImage(
                    model =
                        if (customerProfile.isNotEmpty())
                            customerProfile
                        else
                            R.drawable.default_profile,
                    contentDescription = null,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {

                    Text(
                        displayName,
                        color = Color.White,
                        fontSize = 20.sp
                    )

                    Text(
                        "Customer Chat",
                        color = Color.White.copy(.8f),
                        fontSize = 14.sp
                    )
                }
            }

            /* CHAT LIST */

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(messages) { message ->

                    ChatMessageBubble(
                        message = message,
                        isMe = message.senderId == ownerId,
                        profileImage = customerProfile
                    )
                }
            }
        }
    }
}