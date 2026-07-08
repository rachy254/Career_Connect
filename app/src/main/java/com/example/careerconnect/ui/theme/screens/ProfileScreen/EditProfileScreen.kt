package com.example.careerconnect.ui.theme.screens.ProfileScreen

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careerconnect.models.Profile
import com.example.careerconnect.ui.theme.*
import com.example.careerconnect.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController, viewModel: ProfileViewModel = viewModel()) {
    val context = LocalContext.current
    val currentProfile = viewModel.profile
    val isEmployer = currentProfile.role == "Employer"

    var name by remember { mutableStateOf(currentProfile.name) }
    var email by remember { mutableStateOf(currentProfile.email) }
    var phone by remember { mutableStateOf(currentProfile.phone) }
    var location by remember { mutableStateOf(currentProfile.location) }
    
    // Student Specific
    var university by remember { mutableStateOf(currentProfile.university) }
    var course by remember { mutableStateOf(currentProfile.course) }
    var skills by remember { mutableStateOf(currentProfile.skills) }
    var preferredLocation by remember { mutableStateOf(currentProfile.preferredLocation) }
    var preferredIndustry by remember { mutableStateOf(currentProfile.preferredIndustry) }
    var preferredWorkMode by remember { mutableStateOf(currentProfile.preferredWorkMode) }

    // Employer Specific
    var companyName by remember { mutableStateOf(currentProfile.companyName) }
    var website by remember { mutableStateOf(currentProfile.website) }
    var headquarters by remember { mutableStateOf(currentProfile.headquarters) }
    var companyDescription by remember { mutableStateOf(currentProfile.companyDescription) }
    var socialLinks by remember { mutableStateOf(currentProfile.socialLinks) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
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
                .background(BackgroundOffWhite)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (!isEmployer) {
                // Student/Graduate Form
                EditSectionTitle("Personal Information")
                ProfileTextField(name, { name = it }, "Full Name", Icons.Default.Person)
                ProfileTextField(email, { email = it }, "Email Address", Icons.Default.Email)
                ProfileTextField(phone, { phone = it }, "Phone Number", Icons.Default.Phone)
                ProfileTextField(location, { location = it }, "Location", Icons.Default.LocationOn)

                Spacer(modifier = Modifier.height(24.dp))
                EditSectionTitle("Education")
                ProfileTextField(university, { university = it }, "University/College", Icons.Default.School)
                ProfileTextField(course, { course = it }, "Course", Icons.Default.Book)

                Spacer(modifier = Modifier.height(24.dp))
                EditSectionTitle("Professional Details")
                ProfileTextField(skills, { skills = it }, "Technical Skills (comma separated)", Icons.Default.Psychology)
                
                Spacer(modifier = Modifier.height(24.dp))
                EditSectionTitle("Job Preferences")
                ProfileTextField(preferredLocation, { preferredLocation = it }, "Preferred Location", Icons.Default.Map)
                ProfileTextField(preferredIndustry, { preferredIndustry = it }, "Industry", Icons.Default.BusinessCenter)
                
                Text("Work Mode", style = MaterialTheme.typography.labelLarge, color = TextDarkGray, modifier = Modifier.padding(vertical = 8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("On-site", "Hybrid", "Remote").forEach { mode ->
                        FilterChip(
                            selected = preferredWorkMode == mode,
                            onClick = { preferredWorkMode = mode },
                            label = { Text(mode) }
                        )
                    }
                }
            } else {
                // Employer Form
                EditSectionTitle("Company Details")
                ProfileTextField(companyName, { companyName = it }, "Company Name", Icons.Default.Business)
                ProfileTextField(website, { website = it }, "Website URL", Icons.Default.Language)
                ProfileTextField(headquarters, { headquarters = it }, "Headquarters Location", Icons.Default.LocationCity)
                ProfileTextField(email, { email = it }, "Contact Email", Icons.Default.Email)
                ProfileTextField(phone, { phone = it }, "Phone Number", Icons.Default.Phone)

                Spacer(modifier = Modifier.height(24.dp))
                EditSectionTitle("About Company")
                OutlinedTextField(
                    value = companyDescription,
                    onValueChange = { companyDescription = it },
                    label = { Text("Company Description") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))
                EditSectionTitle("Social Links")
                ProfileTextField(socialLinks, { socialLinks = it }, "Social Media Links (LinkedIn, Twitter, etc.)", Icons.Default.Share)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (name.isEmpty() && !isEmployer) {
                        Toast.makeText(context, "Please enter your name", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (companyName.isEmpty() && isEmployer) {
                        Toast.makeText(context, "Please enter company name", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val updatedProfile = currentProfile.copy(
                        name = name,
                        email = email,
                        phone = phone,
                        location = location,
                        university = university,
                        course = course,
                        skills = skills,
                        preferredLocation = preferredLocation,
                        preferredIndustry = preferredIndustry,
                        preferredWorkMode = preferredWorkMode,
                        companyName = companyName,
                        website = website,
                        headquarters = headquarters,
                        companyDescription = companyDescription,
                        socialLinks = socialLinks
                    )
                    
                    viewModel.updateProfile(updatedProfile)
                    Toast.makeText(context, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text("Save Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun EditSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = PrimaryBlue,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
fun ProfileTextField(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector) {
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
