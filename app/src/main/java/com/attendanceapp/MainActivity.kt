package com.attendanceapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.attendanceapp.data.Graph
import com.attendanceapp.ui.screens.MainScreen
import com.attendanceapp.ui.theme.AttendanceAppTheme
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val montserratFontFamily = FontFamily(
                Font(R.font.montserrat_regular, FontWeight.Normal),
                Font(R.font.montserrat_medium, FontWeight.Medium),
                Font(R.font.montserrat_semibold, FontWeight.SemiBold),
                Font(R.font.montserrat_bold, FontWeight.Bold),
                Font(R.font.montserrat_black, FontWeight.Black)
            )


            val customTypography = Typography(
                bodyLarge = TextStyle(fontFamily = montserratFontFamily),
                titleLarge = TextStyle(fontFamily = montserratFontFamily, fontWeight = FontWeight.Bold)
            )


            AttendanceAppTheme(darkTheme = false, typography = customTypography) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                )
                {
                    val attendanceRepository = Graph.attendanceRepository
                    val classRepository = Graph.classRepository
                    val studentRepository = Graph.studentRepository

                    val classesViewModel = ClassesViewModel(classRepository = classRepository)
                    val addClassViewModel = AddClassViewModel(classRepository = classRepository)
                    val classDetailViewModel = ClassDetailViewModel(
                        classRepository = classRepository,
                        attendanceRepository = attendanceRepository,
                        studentRepository = studentRepository
                        )
                    val manageStudentsViewModel = ManageStudentsViewModel(
                        studentRepository = studentRepository,
                        classRepository = classRepository,
                        attendanceRepository = attendanceRepository
                        )
                    val takeAttendanceViewModel = TakeAttendanceViewModel(
                        studentRepository = studentRepository,
                        attendanceRepository = attendanceRepository
                    )
                    val studentReportsViewModel = StudentReportsViewModel(
                        repository = attendanceRepository,
                        studentRepository = studentRepository
                        )
                    val classAttendanceViewModel = ClassAttendanceViewModel(repository = attendanceRepository)
                    val dayAttendanceViewModel = DayAttendanceViewModel(
                        repository = attendanceRepository,
                        studentRepository = studentRepository
                    )
                    val downloadReportViewModel = DownloadReportViewModel(
                        repository = attendanceRepository,
                        classRepository = classRepository
                        )

                    val studentAttendanceDetailsViewModel = StudentAttendanceDetailsViewModel(
                        repository = attendanceRepository,
                        studentRepository = studentRepository
                    )

                    val importStudentsViewModel = ImportStudentsViewModel(
                        studentRepository = studentRepository,
                        classRepository = classRepository,
                        attendanceRepository = attendanceRepository
                    )

                    val importAttendanceViewModel = ImportAttendanceViewModel(
                        attendanceRepository = attendanceRepository,
                        studentRepository = studentRepository,
                        classRepository = classRepository
                    )

                    MainScreen(
                        addClassViewModel = addClassViewModel,
                        classesViewModel = classesViewModel,
                        classDetailViewModel = classDetailViewModel,
                        manageStudentsViewModel = manageStudentsViewModel,
                        takeAttendanceViewModel = takeAttendanceViewModel,
                        studentReportsViewModel = studentReportsViewModel,
                        classAttendanceViewModel = classAttendanceViewModel,
                        dayAttendanceViewModel = dayAttendanceViewModel,
                        downloadReportViewModel = downloadReportViewModel,
                        studentAttendanceDetailsViewModel = studentAttendanceDetailsViewModel,
                        importStudentsViewModel = importStudentsViewModel,
                        importAttendanceViewModel = importAttendanceViewModel
                    )
                }
            }
        }
    }
}