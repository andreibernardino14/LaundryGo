package com.example.laundrygo.data.repository

import android.net.Uri
import android.util.Log
import com.example.laundrygo.data.model.ShopSettings
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class ShopSettingsRepository {

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()



    suspend fun getSettings(ownerId: String): ShopSettings {
        return try {

            val userDoc = db.collection("users")
                .document(ownerId)
                .get()
                .await()

            val signupName = userDoc.getString("shopName") ?: ""

            val shopDoc = db.collection("shops")
                .document(ownerId)
                .get()
                .await()

            if (shopDoc.exists()) {
                ShopSettings(
                    shopName = shopDoc.getString("shopName") ?: signupName,
                    imageUrl = shopDoc.getString("profileImageUrl") ?: "",
                    maxKilo = shopDoc.getString("maxKilo") ?: "30"
                )
            } else {
                ShopSettings(shopName = signupName)
            }

        } catch (e: Exception) {
            Log.e("GET_SETTINGS_ERROR", e.message.toString())
            ShopSettings()
        }
    }



    suspend fun uploadImage(ownerId: String, uri: Uri): String {
        return try {

            val ref = storage.reference
                .child("shop_docs/$ownerId/profile.jpg")

            ref.putFile(uri).await()

            ref.downloadUrl.await().toString()

        } catch (e: Exception) {
            Log.e("UPLOAD_IMAGE_ERROR", e.message.toString())
            ""
        }
    }



    suspend fun saveSettings(ownerId: String, settings: ShopSettings) {
        try {

            val updates = mapOf(
                "shopName" to settings.shopName,
                "profileImageUrl" to settings.imageUrl,
                "maxKilo" to settings.maxKilo
            )

            db.collection("shops")
                .document(ownerId)
                .update(updates)
                .await()

        } catch (e: Exception) {
            Log.e("SAVE_SETTINGS_ERROR", e.message.toString())
        }
    }
}