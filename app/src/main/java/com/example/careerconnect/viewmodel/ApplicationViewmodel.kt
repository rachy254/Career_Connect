package com.example.careerconnect.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.careerconnect.Repository.ApplicationRepository
import com.example.careerconnect.models.Application
import com.google.firebase.auth.FirebaseAuth

class ApplicationViewmodel : ViewModel() {
    private val repository = ApplicationRepository()
    private val authListener = FirebaseAuth.AuthStateListener {
        fetchData()
        fetchAllApplications()
    }

    private val _applications = mutableStateListOf<Application>()
    val application: List<Application>
        get() = _applications

    private val _allApplications = mutableStateListOf<Application>()
    val allApplications: List<Application> = _allApplications

    var isLoading by mutableStateOf(false)
        private set

    init {
        FirebaseAuth.getInstance().addAuthStateListener(authListener)
        fetchData()
        fetchAllApplications()
    }

    fun fetchData() {
        if (FirebaseAuth.getInstance().currentUser != null) {
            isLoading = true
            repository.fetchUserApplications(_applications)
            isLoading = false
        } else {
            _applications.clear()
            isLoading = false
        }
    }
    
    fun fetchAllApplications() {
        repository.fetchAllApplications { list ->
            _allApplications.clear()
            _allApplications.addAll(list)
        }
    }

    fun applyForJob(application: Application) {
        repository.applyForJob(application)
    }

    fun updateStatus(applicationId: String, newStatus: String) {
        repository.updateApplicationStatus(applicationId, newStatus)
    }

    override fun onCleared() {
        super.onCleared()
        FirebaseAuth.getInstance().removeAuthStateListener(authListener)
    }
}
