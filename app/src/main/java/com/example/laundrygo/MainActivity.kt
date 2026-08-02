package com.example.laundrygo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.laundrygo.navigation.AppNavGraph
import com.example.laundrygo.ui.theme.LaundryGoTheme
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // 🔥 FIREBASE CONNECTION TEST
        testFirebaseConnection()

        setContent {
            LaundryGoTheme {

                val navController = rememberNavController()

                AppNavGraph(navController = navController)

            }
        }
    }

    private fun testFirebaseConnection() {
        val db = FirebaseFirestore.getInstance()

        db.collection("connectionTest")
            .document("testDoc")
            .set(mapOf("status" to "connected"))
    }
}