package com.example.laundrygo.screens.auth.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.laundrygo.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val PrimaryBlue = Color(0xFF0795D9)

@Composable
fun LoginOwnerScreen(
    navController: NavController
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryBlue)
    ) {

        /* ---------- TOP SECTION ---------- */

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.45f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Image(
                painter = painterResource(id = R.drawable.laundrygo_logo),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(115.dp)
            )

            Text(
                text = "Shop Dashboard",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }

        /* ---------- LOGIN CARD ---------- */

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.65f)
                .align(Alignment.BottomCenter),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Color.White
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {

                Text("Email", fontSize = 14.sp, fontWeight = FontWeight.Medium)

                CustomLoginTextField(
                    value = email,
                    onValueChange = { email = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Password", fontSize = 14.sp, fontWeight = FontWeight.Medium)

                CustomLoginTextField(
                    value = password,
                    onValueChange = { password = it },
                    isPassword = true,
                    passwordVisible = passwordVisible,
                    onTogglePassword = { passwordVisible = !passwordVisible }
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {

                        if (email.isBlank() || password.isBlank()) {
                            Toast.makeText(
                                context,
                                "Please fill all fields",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }

                        isLoading = true

                        auth.signInWithEmailAndPassword(
                            email.trim(),
                            password
                        )
                            .addOnSuccessListener { result ->

                                val uid = result.user?.uid
                                if (uid == null) {
                                    isLoading = false
                                    Toast.makeText(
                                        context,
                                        "User not found",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@addOnSuccessListener
                                }

                                // 🔥 DIRECTLY NAVIGATE TO OWNER DASHBOARD
                                db.collection("shops")
                                    .document(uid)
                                    .get()
                                    .addOnSuccessListener { doc ->

                                        isLoading = false

                                        if (!doc.exists()) {
                                            Toast.makeText(
                                                context,
                                                "No shop found for this account",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            return@addOnSuccessListener
                                        }

                                        // Diretso agad sa Dashboard
                                        navController.navigate("owner_dashboard") {
                                            popUpTo("login_owner") {
                                                inclusive = true
                                            }
                                        }
                                    }
                                    .addOnFailureListener {
                                        isLoading = false
                                        Toast.makeText(
                                            context,
                                            "Failed to fetch shop data",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            }
                            .addOnFailureListener {
                                isLoading = false
                                Toast.makeText(
                                    context,
                                    it.message ?: "Login failed",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue
                    ),
                    enabled = !isLoading
                ) {

                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            "Sign In",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = {
                        navController.navigate("signup_owner")
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Don’t have an account?", color = Color.Black)
                }
            }
        }
    }
}