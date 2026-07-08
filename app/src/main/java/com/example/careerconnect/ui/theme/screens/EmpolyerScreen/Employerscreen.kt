package com.example.careerconnect.ui.theme.screens.EmpolyerScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careerconnect.models.Job
import com.example.careerconnect.navigation.*
import com.example.careerconnect.ui.theme.*
import com.example.careerconnect.viewmodel.ApplicationViewmodel
import com.example.careerconnect.viewmodel.JobViewmodel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployerDashboardScreen(
    navController: NavController,
    jobViewmodel: JobViewmodel = viewModel(),
    applicationViewmodel: ApplicationViewmodel = viewModel()
) {
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val jobs = jobViewmodel.jobs.filter { it.postedBy == currentUserId }
    val allApps = applicationViewmodel.allApplications
    
    val totalApplicants = remember(jobs, allApps) {
        allApps.count { app -> jobs.any { job -> job.id == app.jobId } }
    }
    
    var showDeleteDialog by remember { mutableStateOf(false) }
    var jobToDelete by remember { mutableStateOf<String?>(null) }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Job") },
            text = { Text("Are you sure you want to delete this job vacancy? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        jobToDelete?.let { jobViewmodel.deleteJob(it) }
                        showDeleteDialog = false
                    }
                ) {
                    Text("Delete", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PrimaryBlue, selectedTextColor = PrimaryBlue)
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(ROUTE_POST_JOB) },
                    icon = { Icon(Icons.Default.AddCircle, contentDescription = "Post Job") },
                    label = { Text("Post Job") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(ROUTE_PROFILE) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        },
        topBar = {
            TopAppBar(
                title = { Text("Employer Dashboard", fontWeight = FontWeight.Bold, color = TextDarkGray) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundOffWhite),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "Recruitment Summary",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("${jobs.size}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Active Jobs", color = Color.White.copy(alpha = 0.8f))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("$totalApplicants", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Total Applicants", color = Color.White.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Your Job Vacancies", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextDarkGray)
                    TextButton(onClick = { navController.navigate(ROUTE_POST_JOB) }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Post New", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (jobs.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        Text("No jobs posted yet.", color = Color.Gray)
                    }
                }
            } else {
                items(jobs) { job ->
                    EmployerJobCard(
                        job = job,
                        applicantCount = allApps.count { it.jobId == job.id },
                        onEdit = { navController.navigate("edit_job/${job.id}") },
                        onDelete = { 
                            jobToDelete = job.id
                            showDeleteDialog = true
                        },
                        onViewApplicants = { navController.navigate("view_applicants/${job.id}") }
                    )
                }
            }
        }
    }
}

@Composable
fun EmployerJobCard(
    job: Job,
    applicantCount: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onViewApplicants: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = BackgroundOffWhite
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(job.company.take(1).uppercase(), fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(job.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextDarkGray)
                    Text(job.location, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed, modifier = Modifier.size(20.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 0.5.dp, color = LightGray)
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Applicants", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text("$applicantCount Candidates", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextDarkGray)
                }
                Button(
                    onClick = onViewApplicants,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BackgroundOffWhite, contentColor = PrimaryBlue),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                ) {
                    Text("View List", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
