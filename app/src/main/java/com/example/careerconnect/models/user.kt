package com.example.careerconnect.models

data class User(
    var name: String = "",
    var email: String = "",
    var userid: String = "",
    var role: String = "" // Student, Graduate, or Employer
)
