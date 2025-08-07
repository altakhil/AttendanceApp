package com.attendanceapp.ui.screens

sealed class Screen(val route : String) {
    object ClassesScreen :
        Screen("classesScreen") //shows all the classes made by the user and add class

    object AddClassScreen :
        Screen("addClassScreen") //user can add a new class

    object ClassDetailScreen :
        Screen("classDetailScreen") //shows the student count, take attendance, add/remove student, download report(from -> to), delete class

    object TakeAttendanceScreen :
        Screen("takeAttendanceScreen")//shows student card attendance system

    object ConfirmAttendanceScreen :
        Screen("confirmAttendanceScreen")//confirms that the attendance is ok...

    object ManageStudentScreen :
        Screen("manageStudentScreen")//user can crud students

    object DownloadReportScreen :
        Screen("downloadReportScreen")//user can download attendance report from to date

    object ClassAttendanceScreen :
        Screen("classAttendanceScreen")//to see the analytics of the attendance of the class

    object StudentReportsScreen :
        Screen("studentReportsScreen")//to see student wise report for the attendance

    object DayAttendanceScreen :
        Screen("dayAttendanceScreen")// to see daywise attendance of students...

    object StudentAttendanceDetailScreen :
        Screen("studentAttendanceDetail")//shows a detailed calendar ui of the attendance of the student...

    object ClassDataImportScreen :
        Screen("classDataImportScreen")//shows 2 features of importing students and importing/restoring student attendance...

    object ImportStudentsScreen :
        Screen("importStudentsScreen")//screen that takes excel file and saves the students in it to room db...

    object ImportOrRestoreAttendanceScreen :
        Screen("importOrRestoreAttendanceScreen")//this screen takes an excel file and saves all the student data in room db (attendance and the students)
}