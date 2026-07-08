package com.example.careerconnect.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.careerconnect.ui.theme.screens.JobDetailsScreen.JobDetailsScreen
import com.example.careerconnect.viewmodel.JobViewmodel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.careerconnect.ui.theme.screens.JobsScreen.JobsScreen
import com.example.careerconnect.ui.theme.screens.Registerscreen.Registerscreen
import com.example.careerconnect.ui.theme.screens.homescreen.Homescreen
import com.example.careerconnect.ui.theme.screens.loginscreen.Loginscreen
import com.example.careerconnect.ui.theme.screens.splashscreen.SplashScreen
import com.example.careerconnect.ui.theme.screens.ApplicationsScreen.ApplicationScreen
import com.example.careerconnect.ui.theme.screens.ProfileScreen.ProfileScreen
import com.example.careerconnect.ui.theme.screens.ProfileScreen.EditProfileScreen
import com.example.careerconnect.ui.theme.screens.EmpolyerScreen.EmployerDashboardScreen
import com.example.careerconnect.ui.theme.screens.EmpolyerScreen.ViewApplicantsScreen
import com.example.careerconnect.ui.theme.screens.PostJobScreen
import com.example.careerconnect.ui.theme.screens.ApplyForm.ApplyFormScreen
import com.example.careerconnect.viewmodel.ProfileViewModel
import com.example.careerconnect.viewmodel.ApplicationViewmodel

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_SPLASH
) {
    val jobViewmodel: JobViewmodel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    val applicationViewmodel: ApplicationViewmodel = viewModel()

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(animationSpec = tween(400)) + slideInHorizontally(animationSpec = tween(400), initialOffsetX = { 1000 }) },
        exitTransition = { fadeOut(animationSpec = tween(400)) + slideOutHorizontally(animationSpec = tween(400), targetOffsetX = { -1000 }) },
        popEnterTransition = { fadeIn(animationSpec = tween(400)) + slideInHorizontally(animationSpec = tween(400), initialOffsetX = { -1000 }) },
        popExitTransition = { fadeOut(animationSpec = tween(400)) + slideOutHorizontally(animationSpec = tween(400), targetOffsetX = { 1000 }) }
    ) {
        composable(ROUTE_SPLASH) {
            SplashScreen(navController)
        }
        composable(ROUTE_REGISTER) {
            Registerscreen(navController)
        }
        composable(ROUTE_HOME) {
            Homescreen(navController, jobViewmodel = jobViewmodel, profileViewModel = profileViewModel)
        }
        composable(ROUTE_LOGIN){
            Loginscreen(navController)
        }
        composable(ROUTE_JOBS) {
            JobsScreen(navController, jobViewmodel = jobViewmodel)
        }
        composable(ROUTE_APPLICATIONS) {
            ApplicationScreen(navController, viewModel = applicationViewmodel)
        }
        composable(ROUTE_PROFILE) {
            ProfileScreen(navController, viewModel = profileViewModel)
        }
        composable(ROUTE_EDIT_PROFILE) {
            EditProfileScreen(navController, viewModel = profileViewModel)
        }
        composable(ROUTE_EMPLOYER_DASHBOARD) {
            EmployerDashboardScreen(
                navController = navController,
                jobViewmodel = jobViewmodel,
                applicationViewmodel = applicationViewmodel
            )
        }
        composable(ROUTE_POST_JOB){
            PostJobScreen(
                navController = navController,
                jobViewmodel = jobViewmodel
            )
        }
        composable(ROUTE_EDIT_JOB){ backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            PostJobScreen(
                navController = navController,
                jobViewmodel = jobViewmodel,
                jobId = jobId
            )
        }
        composable(ROUTE_VIEW_APPLICANTS){ backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            ViewApplicantsScreen(
                navController = navController,
                jobId = jobId,
                applicationViewmodel = applicationViewmodel,
                jobViewmodel = jobViewmodel
            )
        }
        composable(ROUTE_JOBDETAILS){ backStackEntry->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            JobDetailsScreen(
                navController = navController,
                jobId = jobId,
                jobViewmodel = jobViewmodel
            )
        }
        composable(ROUTE_APPLY_FORM){ backStackEntry->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            ApplyFormScreen(
                navController = navController,
                jobId = jobId,
                jobViewmodel = jobViewmodel,
                applicationViewmodel = applicationViewmodel
            )
        }
    }
}
