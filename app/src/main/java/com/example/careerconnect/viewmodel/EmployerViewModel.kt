package com.example.careerconnect.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.careerconnect.models.PostedJob

class EmployerViewModel : ViewModel() {
    private val _jobs = mutableStateListOf<PostedJob>()
    val jobs: List<PostedJob>
        get() = _jobs

    init {
        // Removed hardcoded loading of jobs
    }

    fun addJob(job: PostedJob) {
        _jobs.add(job)
    }

    fun removeJob(job: PostedJob) {
        _jobs.remove(job)
    }

    fun totalJobs(): Int {
        return _jobs.size
    }

    fun totalApplicants(): Int {
        return _jobs.sumOf { it.applicants }
    }
}
