package com.example.laundrygo.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.laundrygo.R
import com.example.laundrygo.data.model.ChatMessage

private val PrimaryBlue = Color(0xFF0795D9)
private val BubbleGray = Color(0xFFE9ECEF)

@Composable
fun ChatMessageBubble(
    message: ChatMessage,
    isMe: Boolean,
    profileImage: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            if (isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {

        if (!isMe) {

            AsyncImage(
                model =
                    if (profileImage.isNotEmpty())
                        profileImage
                    else
                        R.drawable.default_profile,
                contentDescription = null,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.width(6.dp))
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color =
                if (isMe) PrimaryBlue
                else BubbleGray
        ) {

            Text(
                message.text,
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 10.dp
                ),
                fontSize = 16.sp,
                color =
                    if (isMe) Color.White
                    else Color.Black
            )
        }
    }
}