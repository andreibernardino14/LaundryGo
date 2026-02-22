package com.example.laundrygo.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.laundrygo.R

@Composable
fun RoleSelectionScreen(
    navController: NavController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0795D9))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Let's get Started",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 60.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Image(
            painter = painterResource(id = R.drawable.laundrygo_logo),
            contentDescription = "LaundryGo Logo",
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(120.dp)
        )

        Spacer(modifier = Modifier.weight(0.5f))

        Text(
            text = "Your Time Matters,\nLet Us Do the Laundry!",
            color = Color.White,
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
            lineHeight = 30.sp
        )

        Spacer(modifier = Modifier.weight(1f))


        CustomLaundryButton(
            text = "Laundry Shop Owner",
            onClick = {
                navController.navigate("signup_owner")
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        CustomLaundryButton(
            text = "Customer",
            onClick = {
                navController.navigate("signup_customer")
            }
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun CustomLaundryButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(15.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF039BE5)
        )
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
