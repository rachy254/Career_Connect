package com.example.careerconnect.ui.theme.screens.JobDetailsScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.careerconnect.models.Job
import com.example.careerconnect.ui.theme.BackgroundOffWhite
import com.example.careerconnect.ui.theme.PrimaryBlue
import com.example.careerconnect.ui.theme.TextDarkGray
import com.example.careerconnect.viewmodel.JobViewmodel
import com.example.careerconnect.viewmodel.ApplicationViewmodel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailsScreen(navController: NavController,
                     jobId: String,
                     jobViewmodel: JobViewmodel = viewModel()
 ) {
    val job = jobViewmodel.getJobById(jobId)
    JobDetailsContent(navController, job)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailsContent(navController: NavController, job: Job?) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Job Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = TextDarkGray
                )
            )
        },
        bottomBar = {
            if (job != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = Color.White
                ) {
                    Button(
                        onClick = { 
                            navController.navigate("apply_form/${job.id}") 
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Apply Now", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    ) { padding ->
        if (job == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Job not found")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundOffWhite)
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Card
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier.size(80.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = BackgroundOffWhite
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = job.company.take(1).uppercase(),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = PrimaryBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = job.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextDarkGray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        
                        Text(
                            text = job.company,
                            style = MaterialTheme.typography.titleMedium,
                            color = PrimaryBlue
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            val cleanSalary = job.salary
                                .replace("KSh", "", ignoreCase = true)
                                .replace("Ksh", "", ignoreCase = true)
                                .replace("KES", "", ignoreCase = true)
                                .trim()
                            JobDetailItem(Icons.Default.LocationOn, job.location)
                            JobDetailItem(Icons.Default.Payments, "Ksh $cleanSalary")
                            JobDetailItem(Icons.Default.AccessTime, job.employmentType)
                        }
                    }
                }

                // Description
                Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                    Text(
                        text = "Job Description",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = job.description,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 24.sp,
                        color = TextDarkGray.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = "Required Skills",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = job.skills,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextDarkGray.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.height(100.dp)) // Spacing for bottom bar
                }
            }
        }
    }
}

@Composable
fun JobDetailItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrimaryBlue)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = TextDarkGray.copy(alpha = 0.6f))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun JobDetailsScreenPreview() {
    val mockJob = Job(
        id = "1",
        title = "Android Developer",
        company = "Tech Solutions",
        location = "Nairobi",
        salary = "KES 80,000",
        employmentType = "Full Time",
        description = "Develop Android applications using Kotlin and Jetpack Compose. Work with a team of designers and backend engineers to build seamless user experiences."
    )
    JobDetailsContent(rememberNavController(), job = mockJob)
}
