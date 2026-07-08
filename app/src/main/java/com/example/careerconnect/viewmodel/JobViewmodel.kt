package com.example.careerconnect.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.careerconnect.Repository.JobRepository
import com.example.careerconnect.models.Job
import com.google.firebase.auth.FirebaseAuth

class JobViewmodel : ViewModel() {
    private val repository = JobRepository()
    private val authListener = FirebaseAuth.AuthStateListener {
        fetchJobs()
    }
    
    private val _jobs = mutableStateListOf<Job>()
    val jobs: List<Job> = _jobs

    var isLoading by mutableStateOf(true)
        private set

    init {
        FirebaseAuth.getInstance().addAuthStateListener(authListener)
        fetchJobs()
    }

    fun fetchJobs() {
        isLoading = true
        repository.fetchJobs(object : JobRepository.JobCallback {
            override fun onJobsFetched(jobsList: List<Job>) {
                _jobs.clear()
                _jobs.addAll(jobsList)
                isLoading = false
            }

            override fun onError(error: String) {
                isLoading = false
            }
        })
    }

    fun addJob(job: Job) {
        repository.addJob(job) { success ->
            if (success) {
                // Potential toast or state update
            }
        }
    }

    fun updateJob(job: Job) {
        repository.updateJob(job)
    }

    fun deleteJob(jobId: String) {
        repository.deleteJob(jobId)
    }

    fun getJobById(jobId: String): Job? {
        return _jobs.find { it.id == jobId }
    }

    override fun onCleared() {
        super.onCleared()
        FirebaseAuth.getInstance().removeAuthStateListener(authListener)
    }
}
