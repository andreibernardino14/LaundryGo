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

private val PrimaryBlue = Color(0xFF0795D9)
private val GrayField = Color(0xFFE0E0E0)

@Composable
fun LoginCustomerScreen(
    navController: NavController
) {

    var loginInput by remember { mutableStateOf("") } // Pwedeng Email o Mobile Number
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

        /* ---------- TOP LOGO ---------- */

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.4f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.laundrygo_logo),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(120.dp)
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

                Text("Email or Mobile Number", fontSize = 14.sp, fontWeight = FontWeight.Medium)

                CustomLoginTextField(
                    value = loginInput,
                    onValueChange = { loginInput = it },
                    isPassword = false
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
                        val input = loginInput.trim()

                        if (input.isBlank() || password.isBlank()) {
                            Toast.makeText(
                                context,
                                "Please fill all fields",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }

                        isLoading = true

                        // Check kung Phone Number o Email ang inilagay
                        val isPhone = input.startsWith("+") || input.all { it.isDigit() }

                        if (isPhone) {
                            // KAPAG PHONE NUMBER: Hahanapin ang account email sa Firestore gamit ang phoneNumber
                            val formattedPhone = if (!input.startsWith("+")) "+63${input.removePrefix("0")}" else input

                            db.collection("users")
                                .whereEqualTo("phoneNumber", formattedPhone)
                                .get()
                                .addOnSuccessListener { querySnapshot ->
                                    if (!querySnapshot.isEmpty) {
                                        val userDoc = querySnapshot.documents[0]
                                        val userEmail = userDoc.getString("email") ?: ""

                                        if (userEmail.isNotEmpty()) {
                                            performEmailLogin(auth, db, userEmail, password, navController, context) {
                                                isLoading = false
                                            }
                                        } else {
                                            isLoading = false
                                            Toast.makeText(context, "No email linked to this phone number", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        isLoading = false
                                        Toast.makeText(context, "Mobile number not found", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .addOnFailureListener {
                                    isLoading = false
                                    Toast.makeText(context, "Error checking phone number", Toast.LENGTH_SHORT).show()
                                }
                        } else {
                            // KAPAG EMAIL: Direct Email Login
                            performEmailLogin(auth, db, input, password, navController, context) {
                                isLoading = false
                            }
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
                        navController.navigate("signup_customer")
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Don’t have an account?", color = Color.Black)
                }
            }
        }
    }
}

// Helper Function para sa Email & Password Login
private fun performEmailLogin(
    auth: FirebaseAuth,
    db: FirebaseFirestore,
    email: String,
    pass: String,
    navController: NavController,
    context: android.content.Context,
    onComplete: () -> Unit
) {
    auth.signInWithEmailAndPassword(email, pass)
        .addOnSuccessListener { result ->
            val userId = result.user?.uid
            if (userId == null) {
                onComplete()
                Toast.makeText(context, "User not found", Toast.LENGTH_SHORT).show()
                return@addOnSuccessListener
            }

            db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { doc ->
                    onComplete()
                    val role = doc.getString("role") ?: "customer"

                    if (role == "owner") {
                        navController.navigate("owner_dashboard") {
                            popUpTo(0)
                        }
                    } else {
                        navController.navigate("customer_main") {
                            popUpTo(0)
                        }
                    }
                }
                .addOnFailureListener {
                    onComplete()
                    Toast.makeText(context, "Failed to fetch user data", Toast.LENGTH_SHORT).show()
                }
        }
        .addOnFailureListener {
            onComplete()
            Toast.makeText(context, it.message ?: "Login failed", Toast.LENGTH_SHORT).show()
        }
}

@Composable
fun CustomLoginTextField(
    value: String,
    onValueChange: (String) -> Unit,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: () -> Unit = {}
) {

    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(8.dp),
        visualTransformation =
            if (isPassword && !passwordVisible)
                PasswordVisualTransformation()
            else
                VisualTransformation.None,
        trailingIcon = {
            if (isPassword) {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        imageVector =
                            if (passwordVisible)
                                Icons.Default.VisibilityOff
                            else
                                Icons.Default.Visibility,
                        contentDescription = null
                    )
                }
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = GrayField,
            unfocusedContainerColor = GrayField,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        singleLine = true
    )
}