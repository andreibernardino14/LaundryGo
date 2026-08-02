package com.example.laundrygo.screens.auth.signup

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.laundrygo.R
import com.google.firebase.FirebaseException
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit

@Composable
fun SignupCustomerScreen(
    navController: NavController
) {
    var email by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var isAgreed by remember { mutableStateOf(false) }

    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    // OTP States
    var isOtpSent by remember { mutableStateOf(false) }
    var verificationId by remember { mutableStateOf("") }

    val mainBlue = Color(0xFF0795D9)
    val grayField = Color(0xFFE0E0E0)

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    val activity = context as? Activity

    // Function para i-format ang Phone Number sa +63 format
    fun formatPhoneNumber(phone: String): String {
        val trimmed = phone.trim().replace(" ", "").replace("-", "")
        return when {
            trimmed.startsWith("0") -> "+63" + trimmed.substring(1)
            trimmed.startsWith("63") -> "+$trimmed"
            trimmed.startsWith("+63") -> trimmed
            else -> "+63$trimmed"
        }
    }

    // Helper Function para tapusin ang Sign-Up at i-save sa Firestore
    fun completeAccountCreation(credential: PhoneAuthCredential) {
        val finalPhone = formatPhoneNumber(phoneNumber)

        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val user = result.user

                user?.linkWithCredential(credential)?.addOnCompleteListener { linkTask ->
                    val userData = hashMapOf(
                        "fullName" to fullName,
                        "email" to email.trim(),
                        "phoneNumber" to finalPhone,
                        "role" to "customer",
                        "createdAt" to Timestamp.now()
                    )

                    db.collection("users").document(user.uid)
                        .set(userData)
                        .addOnSuccessListener {
                            isLoading = false
                            Toast.makeText(context, "Account created & verified!", Toast.LENGTH_SHORT).show()
                            navController.navigate("customer_main") {
                                popUpTo("signup_customer") { inclusive = true }
                            }
                        }
                        .addOnFailureListener { e ->
                            isLoading = false
                            Toast.makeText(context, "Failed to save user: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener { e ->
                isLoading = false
                Toast.makeText(context, e.message ?: "Signup failed", Toast.LENGTH_SHORT).show()
            }
    }

    // Firebase Real SMS OTP Callbacks
    val callbacks = remember {
        object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            // 🚀 TINA-TRIGGER ITO KAPAG KUSANG NABASA NG PHONE ANG TOTOONG SMS OTP
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                isLoading = true
                credential.smsCode?.let { code -> otpCode = code }
                completeAccountCreation(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                isLoading = false
                Toast.makeText(context, "SMS Error: ${e.message}", Toast.LENGTH_LONG).show()
            }

            override fun onCodeSent(
                vId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                isLoading = false
                verificationId = vId
                isOtpSent = true
                Toast.makeText(context, "SMS Sent! Waiting for OTP text...", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(mainBlue)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.35f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.laundrygo_logo),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(110.dp)
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.70f)
                .align(Alignment.BottomCenter),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {

                Text("Full Name", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                CustomSignUpTextField(fullName, { fullName = it }, grayField)

                Spacer(modifier = Modifier.height(8.dp))

                Text("Email", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                CustomSignUpTextField(email, { email = it }, grayField, keyboardType = KeyboardType.Email)

                Spacer(modifier = Modifier.height(8.dp))

                Text("Phone Number (e.g., 09123456789)", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                CustomSignUpTextField(phoneNumber, { phoneNumber = it }, grayField, keyboardType = KeyboardType.Phone)

                Spacer(modifier = Modifier.height(8.dp))

                Text("Password", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                CustomSignUpTextField(
                    value = password,
                    onValueChange = { password = it },
                    bgColor = grayField,
                    isPassword = true,
                    passwordVisible = passwordVisible,
                    onTogglePassword = { passwordVisible = !passwordVisible }
                )

                if (isOtpSent) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Enter 6-Digit SMS Code", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = mainBlue)
                    CustomSignUpTextField(
                        value = otpCode,
                        onValueChange = { if (it.length <= 6) otpCode = it },
                        bgColor = grayField,
                        keyboardType = KeyboardType.Number
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isAgreed,
                        onCheckedChange = { isAgreed = it },
                        colors = CheckboxDefaults.colors(checkedColor = mainBlue)
                    )
                    Text(text = "I agree with the terms and conditions", fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        if (email.isBlank() || fullName.isBlank() || password.isBlank() || phoneNumber.isBlank()) {
                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (!isAgreed) {
                            Toast.makeText(context, "You must agree to the terms", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (activity == null) {
                            Toast.makeText(context, "Activity error", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val formattedPhone = formatPhoneNumber(phoneNumber)

                        if (!isOtpSent) {
                            // 📩 1. MAGPADALA NG TOTOONG SMS
                            isLoading = true
                            val options = PhoneAuthOptions.newBuilder(auth)
                                .setPhoneNumber(formattedPhone)
                                .setTimeout(60L, TimeUnit.SECONDS)
                                .setActivity(activity)
                                .setCallbacks(callbacks)
                                .build()
                            PhoneAuthProvider.verifyPhoneNumber(options)
                        } else {
                            // 🔑 2. MANU-MANONG VERIFY KUNG HINDI NAG-AUTO READ
                            if (otpCode.length < 6) {
                                Toast.makeText(context, "Enter 6-digit OTP code", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            isLoading = true
                            val credential = PhoneAuthProvider.getCredential(verificationId, otpCode)
                            completeAccountCreation(credential)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = mainBlue),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = if (!isOtpSent) "Send Real SMS OTP" else "Verify OTP & Sign Up",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                TextButton(
                    onClick = { navController.navigate("login_customer") },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Already have an account?", color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun CustomSignUpTextField(
    value: String,
    onValueChange: (String) -> Unit,
    bgColor: Color,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    onTogglePassword: () -> Unit = {}
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(8.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = {
            if (isPassword) {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null
                    )
                }
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = bgColor,
            unfocusedContainerColor = bgColor,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        singleLine = true
    )
}