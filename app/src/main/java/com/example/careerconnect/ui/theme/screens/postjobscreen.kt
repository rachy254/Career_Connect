package com.example.careerconnect.ui.theme.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.careerconnect.models.Job
import com.example.careerconnect.viewmodel.JobViewmodel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostJobScreen(
    navController: NavController,
    jobViewmodel: JobViewmodel = viewModel(),
    jobId: String? = null
) {
    val existingJob = jobId?.let { jobViewmodel.getJobById(it) }

    var title by remember { mutableStateOf(existingJob?.title ?: "") }
    var company by remember { mutableStateOf(existingJob?.company ?: "") }
    var location by remember { mutableStateOf(existingJob?.location ?: "") }
    var salary by remember { mutableStateOf(existingJob?.salary ?: "") }
    var description by remember { mutableStateOf(existingJob?.description ?: "") }
    var skills by remember { mutableStateOf(existingJob?.skills ?: "") }

    var employmentType by remember { mutableStateOf(existingJob?.employmentType ?: "Full Time") }
    var category by remember { mutableStateOf(existingJob?.category ?: "Software Development") }
    var experience by remember { mutableStateOf(existingJob?.experienceLevel ?: "Entry Level") }
    var workMode by remember { mutableStateOf(existingJob?.workMode ?: "On Site") }
    var deadline by remember { mutableStateOf(existingJob?.applicationDeadline ?: "") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    var employmentExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var experienceExpanded by remember { mutableStateOf(false) }
    var workModeExpanded by remember { mutableStateOf(false) }

    val employmentOptions =
        listOf("Full Time", "Part Time", "Internship", "Contract")

    val categoryOptions =
        listOf(
            "Software Development",
            "Finance",
            "Healthcare",
            "Education",
            "Marketing",
            "Engineering"
        )

    val experienceOptions =
        listOf(
            "Entry Level",
            "Junior",
            "Mid Level",
            "Senior"
        )

    val workModeOptions =
        listOf(
            "On Site",
            "Hybrid",
            "Remote"
        )

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text(if (jobId == null) "Post New Job" else "Edit Job")
                },

                navigationIcon = {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null
                        )

                    }

                }

            )

        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),

            verticalArrangement = Arrangement.spacedBy(16.dp)

        ) {

            errorMessage?.let {
                Text(
                    text = it,
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Job Title") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = company,
                onValueChange = { company = it },
                label = { Text("Company Name") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.Business, null)
                }
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = salary,
                onValueChange = { salary = it },
                label = { Text("Salary") },
                modifier = Modifier.fillMaxWidth(),
            )
            //Employment type dropdown
            ExposedDropdownMenuBox(
                expanded = employmentExpanded,
                onExpandedChange = { employmentExpanded = !employmentExpanded }
            ) {
                OutlinedTextField(
                    value = employmentType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Employment Type") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = employmentExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = employmentExpanded,
                    onDismissRequest = { employmentExpanded = false }
                ) {
                    employmentOptions.forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                employmentType = it
                                employmentExpanded = false
                            }
                        )
                    }
                }
            }
            //category dropdown
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Job Category") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categoryOptions.forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                category = it
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }
            //Experience level dropdown
            ExposedDropdownMenuBox(
                expanded = experienceExpanded,
                onExpandedChange = { experienceExpanded = !experienceExpanded }
            ) {
                OutlinedTextField(
                    value = experience,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Experience Level") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = experienceExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = experienceExpanded,
                    onDismissRequest = { experienceExpanded = false }
                ) {
                    experienceOptions.forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                experience = it
                                experienceExpanded = false
                            }
                        )
                    }
                }
            }
            //Work Mode Dropdown
            // Work Mode Dropdown
            ExposedDropdownMenuBox(
                expanded = workModeExpanded,
                onExpandedChange = { workModeExpanded = !workModeExpanded }
            ) {
                OutlinedTextField(
                    value = workMode,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Work Mode") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = workModeExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = workModeExpanded,
                    onDismissRequest = { workModeExpanded = false }
                ) {
                    workModeOptions.forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                workMode = it
                                workModeExpanded = false
                            }
                        )
                    }
                }
            }
            //DescriptionField
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Job Description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5
            )
            //skills Field
            OutlinedTextField(
                value = skills,
                onValueChange = { skills = it },
                label = { Text("Required Skills") },
                modifier = Modifier.fillMaxWidth()
            )
            //Deadline Field
            OutlinedTextField(
                value = deadline,
                onValueChange = { deadline = it },
                label = { Text("Application Deadline") },
                placeholder = { Text("e.g. 30 July 2026") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                enabled = title.isNotBlank() && company.isNotBlank(),
                onClick = {
                    if (title.isBlank() || company.isBlank() || location.isBlank()) {
                        errorMessage = "Please fill in all required fields"
                        return@Button
                    }

                    val job = Job(
                        id = jobId ?: "",
                        title = title,
                        company = company,
                        logoUrl = existingJob?.logoUrl ?: "",
                        location = location,
                        salary = salary,
                        employmentType = employmentType,
                        category = category,
                        experienceLevel = experience,
                        description = description,
                        skills = skills,
                        applicationDeadline = deadline,
                        workMode = workMode,
                        postedBy = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                    )

                    if (jobId == null) {
                        jobViewmodel.addJob(job)
                    } else {
                        jobViewmodel.updateJob(job)
                    }
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
            ) {
                Text(if (jobId == null) "Post Job" else "Update Job")
            }
        }
    }
}
