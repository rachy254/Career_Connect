package com.example.careerconnect.models

data class Profile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val location: String = "",
    val profilePictureUrl: String = "",
    val role: String = "Student", // Student, Graduate, Employer
    
    // Student/Graduate Specific
    val university: String = "",
    val course: String = "",
    val skills: String = "",
    val preferredLocation: String = "",
    val preferredIndustry: String = "",
    val preferredWorkMode: String = "", // On-site, Hybrid, Remote
    
    // Employer Specific
    val companyName: String = "",
    val website: String = "",
    val headquarters: String = "",
    val companyDescription: String = "",
    val socialLinks: String = ""
)
