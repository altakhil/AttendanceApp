package com.attendanceapp.excel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.io.File

class DeleteFileWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val filePath = inputData.getString("file_path") ?: return Result.failure()

        val file = File(filePath)
        return if (file.exists() && file.delete()) {
            Log.d("Report", "File deleted successfully: $filePath")
            Result.success()
        } else {
            Log.e("Report", "Failed to delete file: $filePath")
            Result.failure()
        }
    }
}
