package com.example.laundrygo.screens.auth.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.laundrygo.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun LoginOwnerScreen(
    navController: NavController
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val mainBlue = Color(0xFF0795D9)
    val grayField = Color(0xFFE0E0E0)

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mainBlue)
    ) {

        // 🔵 HEADER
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

            // Mas dikit na spacing
            Text(
                text = "Shop Dashboard",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.offset(y = (-6).dp)
            )
        }

        // ⚪ WHITE CARD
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

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Email",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                CustomLoginTextField(
                    value = email,
                    onValueChange = { email = it },
                    bgColor = grayField
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Password",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                CustomLoginTextField(
                    value = password,
                    onValueChange = { password = it },
                    bgColor = grayField,
                    isPassword = true,
                    passwordVisible = passwordVisible,
                    onTogglePassword = { passwordVisible = !passwordVisible }
                )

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

                        auth.signInWithEmailAndPassword(email, password)
                            .addOnSuccessListener { result ->

                                val userId = result.user?.uid
                                    ?: return@addOnSuccessListener

                                db.collection("users")
                                    .document(userId)
                                    .get()
                                    .addOnSuccessListener { doc ->

                                        val role = doc.getString("role") ?: ""

                                        if (role == "owner") {
                                            navController.navigate("owner_dashboard") {
                                                popUpTo("owner_login") {
                                                    inclusive = true
                                                }
                                            }
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "This account is not registered as Owner",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                            }
                            .addOnFailureListener {
                                Toast.makeText(
                                    context,
                                    it.message ?: "Login failed",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = mainBlue
                    )
                ) {
                    Text(
                        "Sign In",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = {
                        navController.navigate("signup_owner")
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        "Don’t have an account?",
                        color = Color.Black
                    )
                }
            }
        }
    }
}
