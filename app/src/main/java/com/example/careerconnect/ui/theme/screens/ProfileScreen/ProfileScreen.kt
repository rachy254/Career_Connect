package com.example.careerconnect.ui.theme.screens.ProfileScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careerconnect.data.Authviewmodel
import com.example.careerconnect.navigation.*
import com.example.careerconnect.ui.theme.*
import com.example.careerconnect.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController,
                  viewModel: ProfileViewModel = viewModel()
) {
    val profile = viewModel.profile
    val context = LocalContext.current
    val authViewModel = Authviewmodel(navController, context)
    val isEmployer = profile.role == "Employer"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold, color = TextDarkGray) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                actions = {
                    IconButton(onClick = { /* Settings */ }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = PrimaryBlue)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                if (!isEmployer) {
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate(ROUTE_HOME) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate(ROUTE_JOBS) },
                        icon = { Icon(Icons.Default.Work, contentDescription = "Jobs") },
                        label = { Text("Jobs") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate(ROUTE_APPLICATIONS) },
                        icon = { Icon(Icons.Default.Description, contentDescription = "Applications") },
                        label = { Text("Apps") }
                    )
                } else {
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate(ROUTE_EMPLOYER_DASHBOARD) },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                        label = { Text("Dashboard") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate(ROUTE_POST_JOB) },
                        icon = { Icon(Icons.Default.AddCircle, contentDescription = "Post Job") },
                        label = { Text("Post Job") }
                    )
                }
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryBlue, selectedTextColor = PrimaryBlue)
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundOffWhite)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) { 
            // Profile Header
            Surface(
                modifier = Modifier.size(100.dp),
                shape = CircleShape,
                color = PrimaryBlue.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isEmployer) profile.companyName.take(1).ifEmpty { "C" }.uppercase() else profile.name.take(1).ifEmpty { "U" }.uppercase(),
                        style = MaterialTheme.typography.displaySmall,
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = if (isEmployer) profile.companyName.ifEmpty { "Complete Company Profile" } else profile.name.ifEmpty { "Complete Your Profile" },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextDarkGray
            )
            Text(
                text = if (isEmployer) "Employer" else profile.role,
                style = MaterialTheme.typography.bodyLarge,
                color = PrimaryBlue
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            if (!isEmployer) {
                // Student/Graduate Profile Info
                ProfileSection(title = "Personal Details") {
                    ProfileInfoRow(Icons.Default.Email, "Email", profile.email)
                    if (profile.phone.isNotEmpty()) ProfileInfoRow(Icons.Default.Phone, "Phone", profile.phone)
                    if (profile.location.isNotEmpty()) ProfileInfoRow(Icons.Default.LocationOn, "Location", profile.location)
                }
                
                if (profile.university.isNotEmpty() || profile.course.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    ProfileSection(title = "Education") {
                        if (profile.university.isNotEmpty()) ProfileInfoRow(Icons.Default.School, "University", profile.university)
                        if (profile.course.isNotEmpty()) ProfileInfoRow(Icons.Default.Book, "Course", profile.course)
                    }
                }
                
                if (profile.skills.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    ProfileSection(title = "Technical Skills") {
                        Text(text = profile.skills, style = MaterialTheme.typography.bodyMedium, color = TextDarkGray)
                    }
                }

                if (profile.preferredLocation.isNotEmpty() || profile.preferredWorkMode.isNotEmpty() || profile.preferredIndustry.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    ProfileSection(title = "Job Preferences") {
                        if (profile.preferredLocation.isNotEmpty()) ProfileInfoRow(Icons.Default.Map, "Preferred Location", profile.preferredLocation)
                        if (profile.preferredIndustry.isNotEmpty()) ProfileInfoRow(Icons.Default.BusinessCenter, "Industry", profile.preferredIndustry)
                        if (profile.preferredWorkMode.isNotEmpty()) ProfileInfoRow(Icons.Default.Laptop, "Work Mode", profile.preferredWorkMode)
                    }
                }
            } else {
                // Employer Profile Info
                ProfileSection(title = "Company Details") {
                    ProfileInfoRow(Icons.Default.Business, "Company Name", profile.companyName.ifEmpty { "Not set" })
                    if (profile.website.isNotEmpty()) ProfileInfoRow(Icons.Default.Language, "Website", profile.website)
                    if (profile.headquarters.isNotEmpty()) ProfileInfoRow(Icons.Default.LocationCity, "Headquarters", profile.headquarters)
                    ProfileInfoRow(Icons.Default.Email, "Contact Email", profile.email)
                    if (profile.phone.isNotEmpty()) ProfileInfoRow(Icons.Default.Phone, "Phone", profile.phone)
                }
                
                if (profile.companyDescription.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    ProfileSection(title = "About Company") {
                        Text(
                            text = profile.companyDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextDarkGray.copy(alpha = 0.8f)
                        )
                    }
                }

                if (profile.socialLinks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    ProfileSection(title = "Social Links") {
                        ProfileInfoRow(Icons.Default.Share, "Social Media", profile.socialLinks)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))

            // Actions
            Button(
                onClick = { navController.navigate(ROUTE_EDIT_PROFILE) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                contentPadding = PaddingValues(16.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit Profile", fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            TextButton(
                onClick = {
                    authViewModel.logout()
                },
                colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed)
            ) { 
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout", fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ProfileSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextDarkGray,
            modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
        )
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
fun ProfileInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = PrimaryBlue
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = TextDarkGray)
        }
    }
}
