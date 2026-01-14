package com.ayub.khosa.android_workmanager.workers

import android.Manifest
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.annotation.RequiresPermission
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.ayub.khosa.android_workmanager.R
import com.ayub.khosa.android_workmanager.utils.DELAY_TIME_MILLIS
import com.ayub.khosa.android_workmanager.utils.KEY_BLUR_LEVEL
import com.ayub.khosa.android_workmanager.utils.KEY_IMAGE_URI
import com.ayub.khosa.android_workmanager.utils.PrintLogs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext


class BlurWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override suspend fun doWork(): Result {
        PrintLogs.printInfo(" BlurWorker -> doWork ")
        val resourceUri = inputData.getString(KEY_IMAGE_URI)
        val blurLevel = inputData.getInt(KEY_BLUR_LEVEL, 1)

        makeStatusNotification(
            applicationContext.resources.getString(R.string.blurring_image),
            applicationContext
        )

        return withContext(Dispatchers.IO) {

            // This is an utility function added to emulate slower work.
            delay(DELAY_TIME_MILLIS)

            return@withContext try {
                require(!resourceUri.isNullOrBlank()) {
                    val errorMessage =
                        applicationContext.resources.getString(R.string.invalid_input_uri)
                  PrintLogs.printE("Error -> "+ errorMessage)
                    errorMessage
                }
                val resolver = applicationContext.contentResolver

                val picture = BitmapFactory.decodeStream(
                    resolver.openInputStream(Uri.parse(resourceUri))
                )

                val output = blurBitmap(picture, blurLevel)

                // Write bitmap to a temp file
                val outputUri = writeBitmapToFile(applicationContext, output)

                PrintLogs.printInfo("BlurWorker -> doWork  -- outputUri -> "+outputUri.toString())

                val outputData = workDataOf(KEY_IMAGE_URI to outputUri.toString())

                Result.success(outputData)
            } catch (throwable: Throwable) {
                PrintLogs.printE("Error -> "+
                    applicationContext.resources.getString(R.string.error_applying_blur)+" "+
                    throwable
                )
                Result.failure()
            }
        }
    }
}
