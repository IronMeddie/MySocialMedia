package com.ironmeddie.stogramm.feature_new_post.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.ironmeddie.stogramm.constance.Constance.WORKER_DESC
import com.ironmeddie.stogramm.constance.Constance.WORKER_ERROR_MSG
import com.ironmeddie.stogramm.constance.Constance.WORKER_URI
import com.ironmeddie.stogramm.data.domain.use_case.post_photo_use_case.PostNewPhotoUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import kotlin.random.Random


class AppWorker (
    private val newPhotoUseCase: PostNewPhotoUseCase,
    private val context: Context,
    private val params: WorkerParameters
) : CoroutineWorker(context, params) {

    init {
        Log.d("AppWorker", "AppWorker initialized, useCase: ")
    }


    override suspend fun doWork(): Result {
        Log.d("AppWorker", "doWork upload")
        startForegroundService()
        val description = params.inputData.getString(WORKER_DESC) ?: ""
        val uri = params.inputData.getString(WORKER_URI)?.toUri()
        uri?.let { newPhotoUseCase(it, description) }
            return withContext(Dispatchers.IO) {
                try {
                    uri?.let { newPhotoUseCase(it, description) }
                } catch (e: IOException) {
                    return@withContext Result.failure(
                        workDataOf(
                            WORKER_ERROR_MSG to e.localizedMessage
                        )
                    )
                }
                Result.success()
            }
    }

    private suspend fun startForegroundService() {
        try {
            // Создаем канал уведомлений
            val notificationManager = context.getSystemService(
                NotificationManager::class.java
            )

            if (notificationManager.getNotificationChannel("download_channel") == null) {
                val channel = NotificationChannel(
                    "download_channel",
                    "File download",
                    NotificationManager.IMPORTANCE_LOW
                )
                notificationManager.createNotificationChannel(channel)
            }

            // Создаем уведомление
            val notification = NotificationCompat.Builder(context, "download_channel")
                .setSmallIcon(android.R.drawable.ic_menu_upload)
                .setContentText("Uploading your post...")
                .setContentTitle("Upload in progress")
                .setOngoing(true)
                .setProgress(0, 0, true)
                .build()

            // Указываем тип foreground service
            val foregroundInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ForegroundInfo(
                    0,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC // Или другой подходящий тип
                )
            } else {
                ForegroundInfo(0, notification)
            }

            setForeground(foregroundInfo)
            Log.d("AppWorker", "Foreground service started")

        } catch (e: Exception) {
            Log.e("AppWorker", "Error in startForegroundService: ${e.message}", e)
            throw e
        }
    }

}