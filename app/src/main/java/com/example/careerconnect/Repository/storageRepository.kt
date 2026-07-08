package com.example.careerconnect.Repository



import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class StorageRepository {

    private val storage = FirebaseStorage.getInstance().reference

    fun uploadCompanyLogo(
        imageUri: Uri,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {

        val fileName = "company_logos/${UUID.randomUUID()}.jpg"

        val imageRef = storage.child(fileName)

        imageRef.putFile(imageUri)
            .addOnSuccessListener {

                imageRef.downloadUrl
                    .addOnSuccessListener { uri ->

                        onSuccess(uri.toString())

                    }
                    .addOnFailureListener {

                        onFailure(it.message ?: "Failed to get download URL")

                    }

            }
            .addOnFailureListener {

                onFailure(it.message ?: "Upload failed")

            }

    }
}