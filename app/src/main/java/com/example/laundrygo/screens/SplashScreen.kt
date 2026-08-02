package com.example.laundrygo.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laundrygo.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

private val PrimaryBlue = Color(0xFF0795D9)

@Composable
fun SplashScreen(
    onCustomerLoggedIn: () -> Unit,
    onOwnerLoggedIn: () -> Unit,
    onNotLoggedIn: () -> Unit
) {

    LaunchedEffect(Unit) {

        delay(2000)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()

        val user = auth.currentUser

        if (user != null) {

            val uid = user.uid

            db.collection("shops")
                .document(uid)
                .get()
                .addOnSuccessListener { doc ->

                    if (doc.exists()) {

                        // Owner account
                        onOwnerLoggedIn()

                    } else {

                        // Customer account
                        onCustomerLoggedIn()
                    }
                }
                .addOnFailureListener {

                    // fallback
                    onCustomerLoggedIn()
                }

        } else {

            onNotLoggedIn()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryBlue),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Image(
                painter = painterResource(id = R.drawable.laundrygo_logo),
                contentDescription = "LaundryGo Logo",
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(140.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Your Time Matters,\nLet Us Do the Laundry!",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 34.sp
            )
        }
    }
}