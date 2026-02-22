package com.example.asyncimagedowloader.utils

import android.content.Context
import android.os.Environment
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class FileDownloader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val client = OkHttpClient()

    fun downloadFile(url: String, fileName: String): Flow<Int> = flow {
        try {
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()

            if (!response.isSuccessful) throw Exception("Failed to download file")

            val body = response.body ?: throw Exception("Response body is null")
            val totalBytes = body.contentLength()
            val inputStream = body.byteStream()

            val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadDir, "$fileName.jpg")
            val outputStream = FileOutputStream(file)

            var bytesCopied: Long = 0
            val buffer = ByteArray(8 * 1024)
            var bytes = inputStream.read(buffer)
            var lastProgress = 0

            emit(0)

            while (bytes >= 0) {
                outputStream.write(buffer, 0, bytes)
                bytesCopied += bytes

                val progress = ((bytesCopied * 100) / totalBytes).toInt()

                // Chỉ emit khi % thay đổi để tránh spam UI (Recomposition liên tục)
                if (progress != lastProgress) {
                    emit(progress)
                    lastProgress = progress
                }
                bytes = inputStream.read(buffer)
            }

            outputStream.apply {
                flush()
                close()
            }
            inputStream.close()

            emit(100)
        } catch (e: Exception){
            e.printStackTrace()
            emit(-1)
        }
    }.flowOn(Dispatchers.IO)
}