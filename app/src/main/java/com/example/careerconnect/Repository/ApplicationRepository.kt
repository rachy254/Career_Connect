package com.example.careerconnect.Repository

import android.util.Log
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.careerconnect.models.Application
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ApplicationRepository {
    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    fun applyForJob(application: Application, onComplete: (Boolean) -> Unit = {}) {
        val id = database.child("Applications").push().key ?: return
        val appWithId = application.copy(id = id)
        database.child("Applications")
            .child(id)
            .setValue(appWithId)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onComplete(true)
                } else {
                    Log.e("ApplicationRepository", "Failed to apply", task.exception)
                    onComplete(false)
                }
            }
    }

    fun updateApplicationStatus(applicationId: String, newStatus: String) {
        database.child("Applications")
            .child(applicationId)
            .child("status")
            .setValue(newStatus)
    }

    // Fetch applications for a specific applicant
    fun fetchUserApplications(applications: SnapshotStateList<Application>) {
        val uid = auth.currentUser?.uid ?: return
        database.child("Applications")
            .orderByChild("applicantId")
            .equalTo(uid)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    applications.clear()
                    for (appSnapshot in snapshot.children) {
                        val app = appSnapshot.getValue(Application::class.java)
                        if (app != null) {
                            applications.add(app)
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("ApplicationRepository", "Error fetching user apps: ${error.message}")
                }
            })
    }

    // Fetch applications for a specific job (for employers)
    fun fetchJobApplications(jobId: String, callback: (List<Application>) -> Unit) {
        database.child("Applications")
            .orderByChild("jobId")
            .equalTo(jobId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<Application>()
                    for (appSnapshot in snapshot.children) {
                        val app = appSnapshot.getValue(Application::class.java)
                        if (app != null) {
                            list.add(app)
                        }
                    }
                    callback(list)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("ApplicationRepository", "Error fetching job apps: ${error.message}")
                }
            })
    }
    
    // Fetch all applications (for stats)
    fun fetchAllApplications(callback: (List<Application>) -> Unit) {
        database.child("Applications").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Application>()
                for (appSnapshot in snapshot.children) {
                    val app = appSnapshot.getValue(Application::class.java)
                    if (app != null) {
                        list.add(app)
                    }
                }
                callback(list)
            }

            override fun onCancelled(error: DatabaseError) {
                 Log.e("ApplicationRepository", "Error fetching all apps: ${error.message}")
            }
        })
    }
}
