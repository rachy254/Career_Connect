package com.example.careerconnect.data

import android.content.Context
import android.widget.Toast
import androidx.navigation.NavController
import com.example.careerconnect.models.User
import com.example.careerconnect.navigation.ROUTE_HOME
import com.example.careerconnect.navigation.ROUTE_LOGIN
import com.example.careerconnect.navigation.ROUTE_EMPLOYER_DASHBOARD
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class Authviewmodel(var navController: NavController, var context: Context) {
    var mAuth: FirebaseAuth = FirebaseAuth.getInstance()

    fun signup(name: String, email: String, pass: String, confirmpass: String, role: String) {
        if (name.isBlank() || email.isBlank() || pass.isBlank() || confirmpass.isBlank()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_LONG).show()
            return
        } else if (pass != confirmpass) {
            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_LONG).show()
            return
        } else {
            mAuth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = mAuth.currentUser!!.uid
                    val userData = User(name, email, uid, role)
                    
                    val dbRef = FirebaseDatabase.getInstance().getReference().child("Users").child(uid)
                    dbRef.setValue(userData).addOnCompleteListener { innerTask ->
                        if (innerTask.isSuccessful) {
                            // Also create an initial profile entry
                            val profileRef = FirebaseDatabase.getInstance().getReference().child("Profiles").child(uid)
                            val initialProfile = mapOf(
                                "uid" to uid,
                                "name" to name,
                                "email" to email,
                                "role" to role
                            )
                            profileRef.setValue(initialProfile)

                            Toast.makeText(context, "Account Created Successfully", Toast.LENGTH_LONG).show()
                            if (role == "Employer") {
                                navController.navigate(ROUTE_EMPLOYER_DASHBOARD) {
                                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                                }
                            } else {
                                navController.navigate(ROUTE_HOME) {
                                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                                }
                            }
                        } else {
                            Toast.makeText(context, "Database Error: ${innerTask.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    Toast.makeText(context, "Auth Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }
        mAuth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val uid = mAuth.currentUser?.uid ?: return@addOnCompleteListener
                FirebaseDatabase.getInstance().getReference().child("Users").child(uid).child("role")
                    .get().addOnSuccessListener { snapshot ->
                        val role = snapshot.getValue(String::class.java)
                        Toast.makeText(context, "Successfully logged in", Toast.LENGTH_LONG).show()
                        if (role == "Employer") {
                            navController.navigate(ROUTE_EMPLOYER_DASHBOARD) {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            }
                        } else {
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(navController.graph.startDestinationId) { inclusive = true }
                            }
                        }
                    }.addOnFailureListener {
                        Toast.makeText(context, "Database Error", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(context, "Login Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    fun logout() {
        mAuth.signOut()
        navController.navigate(ROUTE_LOGIN) {
            popUpTo(navController.graph.startDestinationId) { inclusive = true }
        }
    }
}
