package com.example.careerconnect.viewmodel



import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.careerconnect.Repository.StorageRepository

class StorageViewModel : ViewModel() {

    private val repository = StorageRepository()

    var isUploading by mutableStateOf(false)
        private set

    var imageUrl by mutableStateOf("")
        private set

    var errorMessage by mutableStateOf("")
        private set

    fun uploadLogo(imageUri: Uri) {

        isUploading = true

        repository.uploadCompanyLogo(

            imageUri = imageUri,

            onSuccess = {

                imageUrl = it
                isUploading = false

            },

            onFailure = {

                errorMessage = it
                isUploading = false

            }

        )

    }
}