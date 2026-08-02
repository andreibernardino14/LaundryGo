package com.example.laundrygo.data.repository

import android.net.Uri
import com.example.laundrygo.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()



    suspend fun getCurrentUser(): User? {

        val uid = auth.currentUser?.uid ?: return null

        return try {
            val snapshot = db.collection("users")
                .document(uid)
                .get()
                .await()

            snapshot.toObject(User::class.java)

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }



    fun listenToCurrentUser(
        onUpdate: (User?) -> Unit
    ): ListenerRegistration? {

        val uid = auth.currentUser?.uid ?: return null

        return db.collection("users")
            .document(uid)
            .addSnapshotListener { snapshot, _ ->
                val user = snapshot?.toObject(User::class.java)
                onUpdate(user)
            }
    }



    suspend fun updateUserProfile(
        fullName: String,
        phone: String,
        email: String
    ): Boolean {

        val uid = auth.currentUser?.uid ?: return false

        return try {

            val updates = mapOf(
                "fullName" to fullName,
                "phone" to phone,
                "email" to email
            )

            db.collection("users")
                .document(uid)
                .update(updates)
                .await()

            // Sync email to FirebaseAuth
            auth.currentUser?.updateEmail(email)?.await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }



    suspend fun uploadProfileImage(imageUri: Uri): String? {

        val uid = auth.currentUser?.uid ?: return null

        return try {

            // IMPORTANT: no .jpg (must match your storage rule)
            val ref = storage.reference
                .child("profile_images/$uid")

            ref.putFile(imageUri).await()

            ref.downloadUrl.await().toString()

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }



    suspend fun saveProfileImageUrl(url: String): Boolean {

        val uid = auth.currentUser?.uid ?: return false

        return try {

            db.collection("users")
                .document(uid)
                .update("profileImage", url)
                .await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }



    suspend fun deleteProfileImage(): Boolean {

        val uid = auth.currentUser?.uid ?: return false

        return try {

            val ref = storage.reference
                .child("profile_images/$uid")

            ref.delete().await()

            db.collection("users")
                .document(uid)
                .update("profileImage", "")
                .await()

            true

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}