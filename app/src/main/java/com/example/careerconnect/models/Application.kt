package com.example.careerconnect.models

data class Application(
    val id: String = "",
    val jobId: String = "",
    val jobTitle: String = "",
    val company: String = "",
    val employerId: String = "",
    val applicantId: String = "",
    val applicantName: String = "",
    val applicantEmail: String = "",
    val applicantPhone: String = "",
    
    // Education
    val highestQualification: String = "",
    val institution: String = "",
    val course: String = "",
    val graduationYear: String = "",
    
    // Professional
    val skills: String = "",
    val yearsOfExperience: String = "",
    val workExperience: String = "",
    val careerObjective: String = "",
    
    val status: String = "Pending", // Pending, Accepted, Rejected
    val appliedAt: Long = System.currentTimeMillis()
)
