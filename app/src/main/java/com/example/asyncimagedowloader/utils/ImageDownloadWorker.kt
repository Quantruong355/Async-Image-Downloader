package com.example.asyncimagedowloader.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.asyncimagedowloader.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class ImageDownloadWorker(
    context: Context,
    workerParams: WorkerParameters
): CoroutineWorker(context, workerParams) {

    private val NOTIFICATION_ID = 1
    private val CHANNEL_ID = "Download_Channel"

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val urlsArray = inputData.getStringArray("URL_LIST") ?: return@withContext Result.failure()
        val totalImages = urlsArray.size
        var successCount = 0

        setForeground(createForegroundInfo(0,totalImages))

        val client = OkHttpClient()
        val downloadDir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

        urlsArray.forEachIndexed { index, url ->

            //Thêm đoạn check vào đầu
            if (isStopped) {
                return@withContext Result.failure()
            }

            try {
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    val body = response.body
                    if (body != null) {
                        val file = File(downloadDir, "BulkImage_$index.jpg")
                        val outputStream = FileOutputStream(file)

                        val inputStream = body.byteStream()
                        val buffer = ByteArray(8 * 1024)
                        var bytes = inputStream.read(buffer)
                        while (bytes >= 0) {
                            outputStream.write(buffer, 0, bytes)
                            bytes = inputStream.read(buffer)
                        }
                        outputStream.apply { flush(); close() }
                        inputStream.close()

                        successCount++
                        Log.d("Worker", "Tải xong ảnh $index")

                        setForeground(createForegroundInfo(successCount,totalImages))
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (successCount > 0) {
            Result.success()
        } else {
            Result.failure()
        }
    }

    private fun createForegroundInfo(progress: Int, max: Int): ForegroundInfo {
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val cancelIntent = WorkManager.getInstance(applicationContext)
            .createCancelPendingIntent(id)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Tải ảnh nền",
                NotificationManager.IMPORTANCE_LOW
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle("Đang tải danh sách ảnh...")
            .setContentText("Đã tải $progress/$max ảnh")
            .setSmallIcon(R.drawable.download_icon)
            .setProgress(max, progress, false)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_delete, "Cancel", cancelIntent)
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }


}