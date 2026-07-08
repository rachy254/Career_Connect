package com.example.careerconnect.Repository

import android.util.Log
import com.example.careerconnect.models.Job
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class JobRepository {
    private val database = FirebaseDatabase.getInstance().reference

    interface JobCallback {
        fun onJobsFetched(jobsList: List<Job>)
        fun onError(error: String)
    }

    fun addJob(job: Job, onComplete: (Boolean) -> Unit = {}) {
        val jobId = database.child("Jobs").push().key ?: return
        val jobWithId = job.copy(id = jobId)
        database.child("Jobs")
            .child(jobId)
            .setValue(jobWithId)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("JobRepository", "Job added successfully: $jobId")
                    onComplete(true)
                } else {
                    Log.e("JobRepository", "Failed to add job", task.exception)
                    onComplete(false)
                }
            }
    }

    fun updateJob(job: Job, onComplete: (Boolean) -> Unit = {}) {
        if (job.id.isEmpty()) return
        database.child("Jobs")
            .child(job.id)
            .setValue(job)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onComplete(true)
                } else {
                    Log.e("JobRepository", "Failed to update job", task.exception)
                    onComplete(false)
                }
            }
    }

    fun deleteJob(jobId: String, onComplete: (Boolean) -> Unit = {}) {
        database.child("Jobs")
            .child(jobId)
            .removeValue()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onComplete(true)
                } else {
                    Log.e("JobRepository", "Failed to delete job", task.exception)
                    onComplete(false)
                }
            }
    }

    fun fetchJobs(callback: JobCallback) {
        database.child("Jobs").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val jobsList = mutableListOf<Job>()
                Log.d("JobRepository", "Jobs snapshot received: ${snapshot.childrenCount} items")
                for (jobSnapshot in snapshot.children) {
                    try {
                        val job = jobSnapshot.getValue(Job::class.java)
                        if (job != null) {
                            jobsList.add(job)
                        } else {
                            Log.e("JobRepository", "Failed to parse job: ${jobSnapshot.key}")
                        }
                    } catch (e: Exception) {
                        Log.e("JobRepository", "Crash during job parsing: ${jobSnapshot.key}", e)
                    }
                }
                callback.onJobsFetched(jobsList)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("JobRepository", "Database error: ${error.message}")
                callback.onError(error.message)
            }
        })
    }
}
