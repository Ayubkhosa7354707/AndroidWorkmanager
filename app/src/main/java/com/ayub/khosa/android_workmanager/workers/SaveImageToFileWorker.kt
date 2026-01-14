package com.ayub.khosa.android_workmanager.workers

import android.Manifest
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import androidx.annotation.RequiresPermission
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.ayub.khosa.android_workmanager.R
import com.ayub.khosa.android_workmanager.utils.DELAY_TIME_MILLIS
import com.ayub.khosa.android_workmanager.utils.KEY_IMAGE_URI
import com.ayub.khosa.android_workmanager.utils.PrintLogs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class SaveImageToFileWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    private val title = "Blurred Image"
    private val dateFormatter = SimpleDateFormat(
        "yyyy.MM.dd 'at' HH:mm:ss z",
        Locale.getDefault()
    )

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override suspend fun doWork(): Result {
        PrintLogs.printInfo(" SaveImageToFileWorker -> doWork ")
                // Makes a notification when the work starts and slows down the work so that
        // it's easier to see each WorkRequest start, even on emulated devices
        makeStatusNotification(
            applicationContext.resources.getString(R.string.saving_image),
            applicationContext
        )

        return withContext(Dispatchers.IO) {
            delay(DELAY_TIME_MILLIS)
            val resolver = applicationContext.contentResolver
            return@withContext try {
                val resourceUri = inputData.getString(KEY_IMAGE_URI)
                PrintLogs.printInfo("SaveImageToFileWorker resourceUri -- "+resourceUri)
                val bitmap = BitmapFactory.decodeStream(
                    resolver.openInputStream(Uri.parse(resourceUri))
                )
                PrintLogs.printInfo("SaveImageToFileWorker bitmap -- h "+bitmap.height)
                PrintLogs.printInfo("SaveImageToFileWorker bitmap -- w "+bitmap.width)

                val imageUrl = MediaStore.Images.Media.insertImage(
                    resolver, bitmap, title, dateFormatter.format(Date())
                )
                PrintLogs.printInfo("SaveImageToFileWorker imageUrl -- "+imageUrl)
                if (!imageUrl.isNullOrEmpty()) {
                    val output = workDataOf(KEY_IMAGE_URI to imageUrl)
                    PrintLogs.printInfo(" SaveImageToFileWorker "+imageUrl)
                    Result.success(output)
                } else {
                    PrintLogs.printE("Error -> "+
                        applicationContext.resources.getString(
                            R.string.writing_to_mediaStore_failed
                        )
                    )
                    Result.failure()
                }
            } catch (exception: Exception) {

                PrintLogs.printE("Error -> "+
                    applicationContext.resources.getString(R.string.error_saving_image)+" "+
                    exception
                )
                Result.failure()
            }
        }
    }
}
