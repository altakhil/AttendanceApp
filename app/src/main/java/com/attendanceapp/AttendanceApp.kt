package com.attendanceapp

import android.app.Application
import com.attendanceapp.data.Graph

class  AttendanceApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.provide(this) // Initialize Database and Repositories
    }
}
