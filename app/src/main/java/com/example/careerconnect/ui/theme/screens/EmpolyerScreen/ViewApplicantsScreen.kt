package com.example.careerconnect.ui.theme.screens.EmpolyerScreen

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.careerconnect.ui.theme.*
import com.example.careerconnect.viewmodel.ApplicationViewmodel
import com.example.careerconnect.viewmodel.JobViewmodel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewApplicantsScreen(
    navController: NavController,
    jobId: String,
    applicationViewmodel: ApplicationViewmodel = viewModel(),
    jobViewmodel: JobViewmodel = viewModel()
) {
    val context = LocalContext.current
    val job = jobViewmodel.getJobById(jobId)
    val applicants = applicationViewmodel.allApplications.filter { it.jobId == jobId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Manage Applicants", fontWeight = FontWeight.Bold)
                        Text(
                            text = job?.title ?: "Position",
                            style = MaterialTheme.typography.bodySmall,
                            color = PrimaryBlue
                        )
                    }
                },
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
        ) {
            if (applicants.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                        Text("No applications yet", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(applicants) { application ->
                        ApplicantDetailedCard(application) { newStatus ->
                            applicationViewmodel.updateStatus(application.id, newStatus)
                            Toast.makeText(context, "Status updated to $newStatus", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ApplicantDetailedCard(application: Application, onUpdateStatus: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Info
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    color = PrimaryBlue.copy(alpha = 0.1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(application.applicantName.take(1).uppercase(), fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(application.applicantName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(application.applicantEmail, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                StatusBadge(status = application.status)
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Quick Info Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                InfoIconText(Icons.Default.School, application.highestQualification.ifEmpty { "N/A" })
                InfoIconText(Icons.Default.Timeline, "${application.yearsOfExperience} Exp")
            }

            // Expandable Content
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    HorizontalDivider(color = LightGray.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    DetailSection("Education", "${application.course} at ${application.institution} (${application.graduationYear})")
                    DetailSection("Technical Skills", application.skills)
                    DetailSection("Work Experience", application.workExperience)
                    DetailSection("Career Objective", application.careerObjective)
                    DetailSection("Contact Phone", application.applicantPhone)

                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Take Action:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextDarkGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusButton("Accept", SuccessGreen, Modifier.weight(1f)) { onUpdateStatus("Accepted") }
                        StatusButton("Reject", ErrorRed, Modifier.weight(1f)) { onUpdateStatus("Rejected") }
                        StatusButton("Pending", Color.Gray, Modifier.weight(1f)) { onUpdateStatus("Pending") }
                    }
                }
            }

            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(if (expanded) "Show Less" else "View Full Profile", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                Icon(if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, contentDescription = null, tint = PrimaryBlue)
            }
        }
    }
}

@Composable
fun InfoIconText(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
    }
}

@Composable
fun DetailSection(title: String, content: String) {
    if (content.isNotEmpty()) {
        Column(modifier = Modifier.padding(bottom = 12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = PrimaryBlue, fontWeight = FontWeight.Bold)
            Text(content, style = MaterialTheme.typography.bodySmall, color = TextDarkGray)
        }
    }
}

@Composable
fun StatusButton(label: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatusBadge(status: String) {
    val color = when (status) {
        "Accepted" -> SuccessGreen
        "Rejected" -> ErrorRed
        "Pending" -> Color.Gray
        else -> PrimaryBlue
    }
    
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
