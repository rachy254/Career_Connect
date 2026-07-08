package com.example.careerconnect.ui.theme.screens.ApplyForm

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careerconnect.models.Application
import com.example.careerconnect.navigation.ROUTE_APPLICATIONS
import com.example.careerconnect.navigation.ROUTE_HOME
import com.example.careerconnect.ui.theme.*
import com.example.careerconnect.viewmodel.ApplicationViewmodel
import com.example.careerconnect.viewmodel.JobViewmodel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplyFormScreen(
    navController: NavController,
    jobId: String,
    jobViewmodel: JobViewmodel = viewModel(),
    applicationViewmodel: ApplicationViewmodel = viewModel()
) {
    val context = LocalContext.current
    val job = jobViewmodel.getJobById(jobId)
    val user = FirebaseAuth.getInstance().currentUser
    
    // Personal
    var fullName by remember { mutableStateOf(user?.displayName ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var phone by remember { mutableStateOf("") }
    
    // Education
    var highestQualification by remember { mutableStateOf("") }
    var institution by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var graduationYear by remember { mutableStateOf("") }
    
    // Professional
    var skills by remember { mutableStateOf("") }
    var yearsOfExperience by remember { mutableStateOf("") }
    var workExperience by remember { mutableStateOf("") }
    var careerObjective by remember { mutableStateOf("") }
    
    var isSubmitting by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Complete Application", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundOffWhite)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Job Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = PrimaryBlue.copy(alpha = 0.1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = job?.company?.take(1) ?: "J",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = job?.title ?: "Position", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(text = job?.company ?: "Company", style = MaterialTheme.typography.bodyMedium, color = PrimaryBlue)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Form Sections
            ApplySectionTitle("1. Personal Details")
            ApplyTextField(fullName, { fullName = it }, "Full Name", Icons.Default.Person)
            ApplyTextField(email, { email = it }, "Email Address", Icons.Default.Email)
            ApplyTextField(phone, { phone = it }, "Phone Number", Icons.Default.Phone)

            Spacer(modifier = Modifier.height(24.dp))
            ApplySectionTitle("2. Educational Background")
            ApplyTextField(highestQualification, { highestQualification = it }, "Highest Qualification (e.g., Degree)", Icons.Default.School)
            ApplyTextField(institution, { institution = it }, "Institution/University", Icons.Default.Business)
            ApplyTextField(course, { course = it }, "Course of Study", Icons.Default.Book)
            ApplyTextField(graduationYear, { graduationYear = it }, "Graduation Year", Icons.Default.DateRange)

            Spacer(modifier = Modifier.height(24.dp))
            ApplySectionTitle("3. Professional Profile")
            ApplyTextField(skills, { skills = it }, "Skills (e.g., Java, Marketing, Design)", Icons.Default.Psychology)
            ApplyTextField(yearsOfExperience, { yearsOfExperience = it }, "Years of Experience", Icons.Default.Timeline)
            
            OutlinedTextField(
                value = workExperience,
                onValueChange = { workExperience = it },
                label = { Text("Work Experience Summary") },
                modifier = Modifier.fillMaxWidth().height(120.dp).padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = careerObjective,
                onValueChange = { careerObjective = it },
                label = { Text("Career Objective / Why should we hire you?") },
                modifier = Modifier.fillMaxWidth().height(120.dp).padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (fullName.isBlank() || email.isBlank() || phone.isBlank() || highestQualification.isBlank()) {
                        Toast.makeText(context, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    
                    isSubmitting = true
                    val application = Application(
                        jobId = jobId,
                        jobTitle = job?.title ?: "",
                        company = job?.company ?: "",
                        employerId = job?.postedBy ?: "",
                        applicantId = user?.uid ?: "",
                        applicantName = fullName,
                        applicantEmail = email,
                        applicantPhone = phone,
                        highestQualification = highestQualification,
                        institution = institution,
                        course = course,
                        graduationYear = graduationYear,
                        skills = skills,
                        yearsOfExperience = yearsOfExperience,
                        workExperience = workExperience,
                        careerObjective = careerObjective,
                        status = "Pending"
                    )
                    
                    applicationViewmodel.applyForJob(application)
                    Toast.makeText(context, "Application Submitted Successfully!", Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_APPLICATIONS) {
                        popUpTo(ROUTE_HOME)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("SUBMIT APPLICATION", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ApplySectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = PrimaryBlue,
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    )
}

@Composable
fun ApplyTextField(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = PrimaryBlue) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryBlue,
            unfocusedBorderColor = LightGray
        )
    )
}
