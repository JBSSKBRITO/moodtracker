package com.sangeeth.moodtracker.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sangeeth.moodtracker.ui.screens.MainScreen
import com.sangeeth.moodtracker.ui.screens.ReportScreen
import com.sangeeth.moodtracker.ui.screens.DetailScreen
import com.sangeeth.moodtracker.viewmodel.MoodViewModel

sealed class Screen(val route: String) {
    data object Main : Screen("main")
    data object Detail : Screen("detail/{moodId}") {
        fun createRoute(moodId: Long) = "detail/$moodId"
    }
    data object Report : Screen("report")
}

@Composable
fun MoodTrackerNavigation() {
    val navController = rememberNavController()
    val viewModel: MoodViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        composable(Screen.Main.route) {
            MainScreen(
                viewModel = viewModel,
                onMoodClick = { moodId ->
                    navController.navigate(Screen.Detail.createRoute(moodId))
                },
                onReportClick = {
                    navController.navigate(Screen.Report.route)
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("moodId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val moodId = backStackEntry.arguments?.getLong("moodId") ?: 0L
            DetailScreen(
                moodId = moodId,
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Report.route) {
            ReportScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}