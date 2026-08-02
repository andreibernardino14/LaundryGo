package com.example.laundrygo.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class OwnerShopViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun registerOwner(
        shopName: String,
        shopAddress: String,
        email: String,
        phoneNumber: String,
        password: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->

                val uid = result.user?.uid
                if (uid == null) {
                    onFailure("User ID not found")
                    return@addOnSuccessListener
                }

                val shopData = hashMapOf(
                    "shopName" to shopName,
                    "shopAddress" to shopAddress,
                    "email" to email,
                    "phoneNumber" to phoneNumber,
                    "verificationStatus" to "incomplete",
                    "createdAt" to FieldValue.serverTimestamp()
                )

                db.collection("shops")
                    .document(uid)   // 🔥 USE UID AS DOCUMENT ID
                    .set(shopData)
                    .addOnSuccessListener {
                        onSuccess()
                    }
                    .addOnFailureListener {
                        onFailure("Failed to save shop info")
                    }
            }
            .addOnFailureListener {
                onFailure(it.message ?: "Registration failed")
            }
    }
}