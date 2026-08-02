package com.example.laundrygo.viewmodel

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laundrygo.data.model.ShopSettings
import com.example.laundrygo.data.repository.ShopSettingsRepository
import kotlinx.coroutines.launch

class ShopSettingsViewModel : ViewModel() {

    private val repository = ShopSettingsRepository()

    var settings = mutableStateOf(ShopSettings())
        private set

    var isLoading = mutableStateOf(false)
        private set



    fun load(ownerId: String) {
        viewModelScope.launch {
            try {
                isLoading.value = true
                val result = repository.getSettings(ownerId)
                settings.value = result
            } catch (e: Exception) {
                Log.e("LOAD_SETTINGS_ERROR", e.message.toString())
            } finally {
                isLoading.value = false
            }
        }
    }



    fun update(newSettings: ShopSettings) {
        settings.value = newSettings
    }



    fun uploadPhoto(ownerId: String, uri: Uri) {
        viewModelScope.launch {
            try {
                isLoading.value = true

                // IMPORTANT: repository must upload to:
                // shop_docs/{ownerId}/profile.jpg
                val imageUrl = repository.uploadImage(ownerId, uri)

                if (imageUrl.isNotEmpty()) {
                    settings.value = settings.value.copy(
                        imageUrl = imageUrl
                    )

                    // optional auto-save after upload
                    repository.saveSettings(ownerId, settings.value)
                }

            } catch (e: Exception) {
                Log.e("UPLOAD_PHOTO_ERROR", e.message.toString())
            } finally {
                isLoading.value = false
            }
        }
    }



    fun save(ownerId: String) {
        viewModelScope.launch {
            try {
                isLoading.value = true
                repository.saveSettings(ownerId, settings.value)
            } catch (e: Exception) {
                Log.e("SAVE_SETTINGS_ERROR", e.message.toString())
            } finally {
                isLoading.value = false
            }
        }
    }
}