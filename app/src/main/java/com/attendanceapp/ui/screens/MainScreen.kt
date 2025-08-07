package com.attendanceapp.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.attendanceapp.viewmodels.AddClassViewModel
import com.attendanceapp.viewmodels.ClassAttendanceViewModel
import com.attendanceapp.viewmodels.ClassDetailViewModel
import com.attendanceapp.viewmodels.ClassesViewModel
import com.attendanceapp.viewmodels.DayAttendanceViewModel
import com.attendanceapp.viewmodels.DownloadReportViewModel
import com.attendanceapp.viewmodels.ImportAttendanceViewModel
import com.attendanceapp.viewmodels.ImportStudentsViewModel
import com.attendanceapp.viewmodels.ManageStudentsViewModel
import com.attendanceapp.viewmodels.StudentAttendanceDetailsViewModel
import com.attendanceapp.viewmodels.StudentReportsViewModel
import com.attendanceapp.viewmodels.TakeAttendanceViewModel

@Composable
fun MainScreen(
    classesViewModel: ClassesViewModel,
    addClassViewModel: AddClassViewModel,
    classDetailViewModel: ClassDetailViewModel,
    manageStudentsViewModel: ManageStudentsViewModel,
    takeAttendanceViewModel: TakeAttendanceViewModel,
    classAttendanceViewModel: ClassAttendanceViewModel,
    studentReportsViewModel: StudentReportsViewModel,
    dayAttendanceViewModel: DayAttendanceViewModel,
    downloadReportViewModel: DownloadReportViewModel,
    studentAttendanceDetailsViewModel: StudentAttendanceDetailsViewModel,
    importStudentsViewModel: ImportStudentsViewModel,
    importAttendanceViewModel: ImportAttendanceViewModel
)
{
    val navController = rememberNavController()

    NavHost(startDestination = Screen.ClassesScreen.route, navController = navController)
    {
        composable(route = Screen.ClassesScreen.route,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        )
        {
            ClassesScreen(
                navController = navController,
                viewModel = classesViewModel
            )
        }
        composable(Screen.AddClassScreen.route,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        )
        {
            AddClassScreen(
                navController = navController,
                addClassViewModel = addClassViewModel
            )
        }
        composable(
            route = "${Screen.ClassDetailScreen.route}/{classId}",
            arguments = listOf(navArgument("classId") { type = NavType.LongType }),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        )
        { backStackEntry ->
            val classId = backStackEntry.arguments?.getLong("classId")
            if (classId != null) {

                ClassDetailScreen(
                    navController = navController,
                    classId = classId,
                    viewModel = classDetailViewModel
                )

            }
        }
        composable(
            route = "${Screen.TakeAttendanceScreen.route}/{classId}",
            arguments = listOf(navArgument("classId") { type = NavType.LongType }),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }

        )
        { backStackEntry ->
            val classId = backStackEntry.arguments?.getLong("classId")
            if (classId != null) {

                TakeAttendanceScreen(
                    navController = navController,
                    classId = classId,
                    viewModel = takeAttendanceViewModel
                )

            }
        }
        composable(
            route = "${Screen.ConfirmAttendanceScreen.route}/{classId}",
            arguments = listOf(navArgument("classId") { type = NavType.LongType }),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }

        )
        { backStackEntry ->
            val classId = backStackEntry.arguments?.getLong("classId")
            if (classId != null) {

                ConfirmAttendanceScreen(
                    navController = navController,
                    classId = classId,
                    viewModel = takeAttendanceViewModel
                )

            }
        }
        composable(
            route = "${Screen.ManageStudentScreen.route}/{classId}",
            arguments = listOf(navArgument("classId") { type = NavType.LongType }),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }

        )
        { backStackEntry ->
            val classId = backStackEntry.arguments?.getLong("classId")
            if (classId != null) {

                ManageStudentsScreen(
                    navController = navController,
                    classId = classId,
                    viewModel = manageStudentsViewModel

                )

            }
        }
        composable(
            route = "${Screen.DownloadReportScreen.route}/{classId}",
            arguments = listOf(navArgument("classId") { type = NavType.LongType }),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }

        )
        { backStackEntry ->
            val classId = backStackEntry.arguments?.getLong("classId")
            if (classId != null) {

                DownloadReportScreen(
                    navController = navController,
                    classId = classId,
                    viewModel = downloadReportViewModel
                    )

            }
        }
        composable(
            route = "${Screen.ClassAttendanceScreen.route}/{classId}",
            arguments = listOf(navArgument("classId") { type = NavType.LongType }),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }

        )
        { backStackEntry ->
            val classId = backStackEntry.arguments?.getLong("classId")
            if (classId != null) {

                ClassAttendanceScreen(
                    navController = navController,
                    classId = classId,
                    viewModel = classAttendanceViewModel,
                )

            }
        }
        composable(
            route = "${Screen.StudentReportsScreen.route}/{classId}",
            arguments = listOf(navArgument("classId") { type = NavType.LongType }),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }

        )
        { backStackEntry ->
            val classId = backStackEntry.arguments?.getLong("classId")
            if (classId != null) {

                StudentReportsScreen(
                    navController = navController,
                    classId = classId,
                    viewModel = studentReportsViewModel,
                )

            }
        }

        composable(
            route = "${Screen.ClassDataImportScreen.route}/{classId}",
            arguments = listOf(navArgument("classId") { type = NavType.LongType }),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        )
        {
            backStackEntry ->
            val classId = backStackEntry.arguments?.getLong("classId")
            if (classId != null) {

                ClassDataImportScreen(
                    navController = navController,
                    classId = classId
                )

            }

        }


        composable(
            route = "${Screen.ImportStudentsScreen.route}/{classId}",
            arguments = listOf(navArgument("classId") { type = NavType.LongType }),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        )
        {
            backStackEntry ->
            val classId = backStackEntry.arguments?.getLong("classId")
            if (classId != null) {

                ImportStudentsScreen(
                    navController = navController,
                    classId = classId,
                    viewModel = importStudentsViewModel
                )

            }
        }

        composable(
            route = "${Screen.ImportOrRestoreAttendanceScreen.route}/{classId}",
            arguments = listOf(navArgument("classId") { type = NavType.LongType }),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        )
        {
            backStackEntry ->
            val classId = backStackEntry.arguments?.getLong("classId")
            if (classId != null) {

                ImportOrRestoreAttendanceScreen(
                    navController = navController,
                    classId = classId,
                    viewModel = importAttendanceViewModel
                )

            }

        }


        composable(
            route = "${Screen.StudentAttendanceDetailScreen.route}/{studentId}",
            arguments = listOf(navArgument("studentId") { type = NavType.LongType }),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }

        )
        { backStackEntry ->
            val studentId = backStackEntry.arguments?.getLong("studentId")
            if (studentId != null) {

                StudentAttendanceDetailsScreen(
                    navController = navController,
                    studentId = studentId,
                    viewModel = studentAttendanceDetailsViewModel,
                )

            }
        }

        composable(
            route = "${Screen.DayAttendanceScreen.route}/{classId}/{date}",
            arguments = listOf(
                navArgument("classId") { type = NavType.LongType },
                navArgument("date") { type = NavType.StringType }
            ),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }

        )
        { backStackEntry ->
            val classId = backStackEntry.arguments?.getLong("classId")
            val date = backStackEntry.arguments?.getString("date")

            if (classId != null && date != null) {
                DayAttendanceScreen(
                    classId = classId,
                    date = date,
                    navController = navController,
                    viewModel = dayAttendanceViewModel
                )
            }
        }
    }
}