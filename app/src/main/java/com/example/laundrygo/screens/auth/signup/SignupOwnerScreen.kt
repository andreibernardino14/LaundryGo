package com.example.laundrygo.screens.owner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopInfoScreen(
    navController: NavController
) {

    var shopName by remember { mutableStateOf("") }
    var shopAddress by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }

    val primaryBlue = Color(0xFF0091EA)

    val isFormValid =
        shopName.isNotBlank() &&
                shopAddress.isNotBlank() &&
                email.isNotBlank() &&
                phoneNumber.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Shop Information", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        },
        bottomBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    OutlinedButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color.LightGray)
                    ) {
                        Text("Back", color = Color.Gray)
                    }

                    Button(
                        onClick = {
                            navController.navigate("business_info")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        enabled = isFormValid,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                    ) {
                        Text("Next", color = Color.White)
                    }
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {

            ShopStepper(primaryColor = primaryBlue)

            Spacer(modifier = Modifier.height(32.dp))

            CleanInputField(
                label = "Shop Name*",
                value = shopName,
                onValueChange = { if (it.length <= 30) shopName = it },
                showCounter = true
            )

            CleanInputField(
                label = "Shop Address*",
                value = shopAddress,
                onValueChange = { shopAddress = it }
            )

            CleanInputField(
                label = "Email*",
                value = email,
                onValueChange = { email = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            CleanInputField(
                label = "Phone Number*",
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(
                onClick = {
                    navController.navigate("owner_login")
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = "Already have an account?",
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

@Composable
fun CleanInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    showCounter: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = Color.DarkGray, fontSize = 13.sp)
            if (showCounter) {
                Text("${value.length}/30", fontSize = 12.sp, color = Color.Gray)
            }
        }

        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = keyboardOptions,
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedIndicatorColor = Color.LightGray,
                focusedIndicatorColor = Color(0xFF0091EA)
            ),
            singleLine = true
        )
    }
}

@Composable
fun ShopStepper(primaryColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = 2.dp,
                color = primaryColor
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StepCircle(isActive = true, primaryColor = primaryColor)
                StepCircle(isActive = false, primaryColor = primaryColor)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Shop Information", fontSize = 11.sp, color = primaryColor)
            Text("Business Information", fontSize = 11.sp, color = Color.LightGray)
        }
    }
}

@Composable
fun StepCircle(
    isActive: Boolean,
    primaryColor: Color
) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .background(Color.White, CircleShape)
            .border(
                width = 2.dp,
                color = if (isActive) primaryColor else Color.LightGray,
                shape = CircleShape
            )
    )
}
