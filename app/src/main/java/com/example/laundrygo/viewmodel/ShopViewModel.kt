package com.example.laundrygo.viewmodel

import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laundrygo.data.model.Shop
import com.example.laundrygo.data.repository.ShopRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ShopViewModel : ViewModel() {

    private val repository = ShopRepository()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private var singleShopListener: ListenerRegistration? = null
    private var approvedShopsListener: ListenerRegistration? = null

    var shop = mutableStateOf<Shop?>(null)
        private set

    var shops = mutableStateOf<List<Shop>>(emptyList())
        private set

    var isLoading = mutableStateOf(false)
        private set


    fun loadShop(ownerId: String) {

        singleShopListener?.remove()

        singleShopListener =
            repository.listenShopById(ownerId) {
                shop.value = it
            }
    }


    fun createShop(
        ownerId: String,
        shopName: String,
        address: String
    ) {

        isLoading.value = true

        repository.createShop(
            ownerId = ownerId,
            shopName = shopName,
            address = address
        ) {
            isLoading.value = false
        }
    }


    fun updateShop(updatedShop: Shop) {

        isLoading.value = true

        repository.updateShop(updatedShop) {
            isLoading.value = false
        }
    }


    fun uploadPhoto(ownerId: String, uri: Uri) {

        viewModelScope.launch {

            try {

                val ref = storage.reference
                    .child("shop_profiles/$ownerId.jpg")

                ref.putFile(uri).await()

                val downloadUrl = ref.downloadUrl.await().toString()

                db.collection("shops")
                    .document(ownerId)
                    .set(
                        mapOf("profileImageUrl" to downloadUrl),
                        SetOptions.merge()
                    )
                    .await()

                loadShop(ownerId)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun uploadCoverPhoto(ownerId: String, uri: Uri) {

        viewModelScope.launch {

            try {

                val ref = storage.reference
                    .child("shop_covers/$ownerId.jpg")

                ref.putFile(uri).await()

                val downloadUrl = ref.downloadUrl.await().toString()

                db.collection("shops")
                    .document(ownerId)
                    .set(
                        mapOf("coverImageUrl" to downloadUrl),
                        SetOptions.merge()
                    )
                    .await()

                loadShop(ownerId)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun saveShopSettings(
        shopId: String,
        phoneNumber: String,
        maxKilo: String,
        washPrice: String,
        dryPrice: String,
        foldPrice: String,
        fullServicePrice: String,
        walkIn: Boolean,
        pickupDelivery: Boolean
    ) {

        viewModelScope.launch {

            try {

                isLoading.value = true

                val data = mapOf(
                    "phoneNumber" to phoneNumber,
                    "maxKilo" to maxKilo,
                    "washPrice" to washPrice,
                    "dryPrice" to dryPrice,
                    "foldPrice" to foldPrice,
                    "fullServicePrice" to fullServicePrice,
                    "walkIn" to walkIn,
                    "pickupDelivery" to pickupDelivery
                )

                db.collection("shops")
                    .document(shopId)
                    .set(data, SetOptions.merge())
                    .await()

                loadShop(shopId)

                isLoading.value = false

            } catch (e: Exception) {

                isLoading.value = false
                e.printStackTrace()
            }
        }
    }


    fun loadApprovedShops() {

        approvedShopsListener?.remove()

        approvedShopsListener =
            db.collection("shops")
                .whereEqualTo("verificationStatus", "approved")
                .addSnapshotListener { snapshot, _ ->

                    if (snapshot != null) {

                        val list = mutableListOf<Shop>()

                        for (doc in snapshot.documents) {

                            val shop = doc.toObject(Shop::class.java)

                            if (shop != null && shop.shopName.isNotEmpty()) {

                                val shopWithId = shop.copy(id = doc.id)
                                list.add(shopWithId)

                            }
                        }

                        shops.value = list
                    }
                }
    }


    override fun onCleared() {
        super.onCleared()

        singleShopListener?.remove()
        approvedShopsListener?.remove()
    }
}