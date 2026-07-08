package com.example.careerconnect.Repository

import com.example.careerconnect.models.Profile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ProfileRepository {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    fun saveProfile(profile: Profile) {
        val uid = auth.currentUser?.uid ?: return
        database.child("Profiles")
            .child(uid)
            .setValue(profile)
    }

    fun fetchProfile(onResult: (Profile?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(null)
            return
        }

        database.child("Profiles").child(uid).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val profile = snapshot.getValue(Profile::class.java)
                onResult(profile)
            }

            override fun onCancelled(error: DatabaseError) {
                onResult(null)
            }
        })
    }
}
