package com.example.laundrygo.screens.customer

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.laundrygo.data.repository.UserRepository
import kotlinx.coroutines.launch

private val PrimaryBlue = Color(0xFF0795D9)
private val ScreenBg = Color(0xFFF4F6F8)

@Composable
fun ProfileSettingsScreen(navController: NavController) {

    val repository = remember { UserRepository() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var profileImageUrl by remember { mutableStateOf("") }

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri = uri
    }

    /* ---------------- LOAD USER ---------------- */

    LaunchedEffect(Unit) {
        val user = repository.getCurrentUser()
        user?.let {
            name = it.fullName
            phone = it.phone
            email = it.email
            profileImageUrl = it.profileImage
        }
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
    ) {

        /* ---------------- HEADER ---------------- */

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryBlue)
                .statusBarsPadding()
                .padding(bottom = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }

                Text(
                    "Profile Settings",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
            return
        }

        Column(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            /* ---------------- PROFILE IMAGE ---------------- */

            Box(contentAlignment = Alignment.BottomEnd) {

                when {
                    selectedImageUri != null -> {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = null,
                            modifier = Modifier
                                .size(110.dp)
                                .background(Color.LightGray, CircleShape)
                        )
                    }

                    profileImageUrl.isNotEmpty() -> {
                        AsyncImage(
                            model = profileImageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(110.dp)
                                .background(Color.LightGray, CircleShape)
                        )
                    }

                    else -> {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .background(Color.LightGray, CircleShape)
                        )
                    }
                }

                IconButton(
                    onClick = { imagePicker.launch("image/*") }
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .size(34.dp)
                            .background(PrimaryBlue, CircleShape)
                            .padding(6.dp)
                    )
                }
            }

            Spacer(Modifier.height(30.dp))

            /* ---------------- TEXT FIELDS ---------------- */

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            OutlinedButton(
                onClick = { },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Change Password")
            }

            Spacer(Modifier.height(24.dp))

            /* ---------------- SAVE BUTTON ---------------- */

            Button(
                onClick = {

                    scope.launch {

                        var finalImageUrl = profileImageUrl

                        if (selectedImageUri != null) {

                            val uploadedUrl =
                                repository.uploadProfileImage(selectedImageUri!!)

                            if (uploadedUrl != null) {
                                repository.saveProfileImageUrl(uploadedUrl)
                                finalImageUrl = uploadedUrl
                            }
                        }

                        val success = repository.updateUserProfile(
                            fullName = name,
                            phone = phone,
                            email = email
                        )

                        if (success) {
                            Toast.makeText(
                                context,
                                "Profile updated successfully",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                "Update failed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Save Changes")
            }
        }
    }
}