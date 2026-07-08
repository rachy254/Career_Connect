package com.example.careerconnect.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.careerconnect.Repository.ProfileRepository
import com.example.careerconnect.models.Profile
import com.example.careerconnect.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfileViewModel : ViewModel() {
    private val repository = ProfileRepository()
    private val authListener = FirebaseAuth.AuthStateListener {
        fetchData()
    }

    var profile by mutableStateOf(Profile())
        private set

    init {
        FirebaseAuth.getInstance().addAuthStateListener(authListener)
        fetchData()
    }

    fun fetchData() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        
        // First get the role from Users node
        FirebaseDatabase.getInstance().getReference().child("Users").child(uid)
            .get().addOnSuccessListener { snapshot ->
                try {
                    val userObj = snapshot.getValue(User::class.java)
                    val role = userObj?.role ?: "Student"
                    
                    // Then get full profile details
                    repository.fetchProfile { fetchedProfile ->
                        if (fetchedProfile != null) {
                            // Use name from Profiles, but fallback to Users node name if empty
                            val displayName = if (fetchedProfile.name.isNotEmpty()) fetchedProfile.name else (userObj?.name ?: "")
                            profile = fetchedProfile.copy(role = role, name = displayName)
                        } else {
                            // If no profile yet, at least keep the role and name from Users node
                            profile = Profile(name = userObj?.name ?: "", email = userObj?.email ?: "", role = role)
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ProfileViewModel", "Error parsing user data", e)
                }
            }.addOnFailureListener {
                android.util.Log.e("ProfileViewModel", "Error fetching user data", it)
            }
    }

    fun updateProfile(updatedProfile: Profile) {
        repository.saveProfile(updatedProfile)
        profile = updatedProfile
    }

    override fun onCleared() {
        super.onCleared()
        FirebaseAuth.getInstance().removeAuthStateListener(authListener)
    }
}
