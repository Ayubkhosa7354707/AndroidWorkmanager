package com.ayub.khosa.android_workmanager.workers

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Context.NOTIFICATION_SERVICE
import android.graphics.Bitmap
import android.net.Uri
import androidx.annotation.RequiresPermission
import androidx.annotation.WorkerThread
import androidx.core.app.NotificationCompat
import com.ayub.khosa.android_workmanager.R
import com.ayub.khosa.android_workmanager.utils.CHANNEL_ID
import com.ayub.khosa.android_workmanager.utils.NOTIFICATION_ID
import com.ayub.khosa.android_workmanager.utils.NOTIFICATION_TITLE
import com.ayub.khosa.android_workmanager.utils.OUTPUT_PATH
import com.ayub.khosa.android_workmanager.utils.PrintLogs
import com.ayub.khosa.android_workmanager.utils.VERBOSE_NOTIFICATION_CHANNEL_DESCRIPTION
import com.ayub.khosa.android_workmanager.utils.VERBOSE_NOTIFICATION_CHANNEL_NAME
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID
import kotlin.random.Random



@RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
fun makeStatusNotification(message: String, context: Context) {
    PrintLogs.printInfo(" makeStatusNotification "+message)
    sendNotification(message,context)
    // Make a channel if necessary


//
//        // Create the NotificationChannel, but only on API 26+ because
//        // the NotificationChannel class is new and not in the support library
//        val name = VERBOSE_NOTIFICATION_CHANNEL_NAME
//        val description = VERBOSE_NOTIFICATION_CHANNEL_DESCRIPTION
//        val importance = NotificationManager.IMPORTANCE_HIGH
//        val channel = NotificationChannel(CHANNEL_ID, name, importance)
//        channel.description = description
//
//        // Add the channel
//        val notificationManager =
//            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager?
//
//        notificationManager?.createNotificationChannel(channel)
//
//
//    // Create the notification
//    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
//        .setSmallIcon(R.drawable.ic_launcher_foreground)
//        .setContentTitle(NOTIFICATION_TITLE)
//        .setContentText(message)
//        .setPriority(NotificationCompat.PRIORITY_HIGH)
//        .setVibrate(LongArray(0))
//
//    // Show the notification
//    NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
}


private fun sendNotification(message: String, context: Context) {

    val notificationManager = context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager


        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        val name = VERBOSE_NOTIFICATION_CHANNEL_NAME
        val description = VERBOSE_NOTIFICATION_CHANNEL_DESCRIPTION
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(CHANNEL_ID, name, importance)
        channel.description = description
    notificationManager.createNotificationChannel(channel)

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setContentTitle("Title :  "+NOTIFICATION_TITLE )
        .setContentText("Message : " + message)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setPriority(NotificationManager.IMPORTANCE_HIGH)
        .setAutoCancel(true)  // finalizes the creation
        .setVibrate(LongArray(0))

    notificationManager.notify(NOTIFICATION_ID, notification.build())

    PrintLogs.printInfo(" notification sent ")

}
/**
 * Blurs the given Bitmap image
 * @param bitmap Image to blur
 * @param blurLevel Blur level input
 * @return Blurred bitmap image
 */
@WorkerThread
fun blurBitmap(bitmap: Bitmap, blurLevel: Int): Bitmap {
    PrintLogs.printInfo("  blurBitmap "+blurLevel
            +" -- "+bitmap.width
            +" -- "+bitmap.height)
    val input = Bitmap.createScaledBitmap(
        bitmap,
        bitmap.width/(blurLevel*5),
        bitmap.height/(blurLevel*5),
        true
    )
    return Bitmap.createScaledBitmap(input, bitmap.width, bitmap.height, true)
}

/**
 * Writes bitmap to a temporary file and returns the Uri for the file
 * @param applicationContext Application context
 * @param bitmap Bitmap to write to temp file
 * @return Uri for temp file with bitmap
 * @throws FileNotFoundException Throws if bitmap file cannot be found
 */
@Throws(FileNotFoundException::class)
fun writeBitmapToFile(applicationContext: Context, bitmap: Bitmap): Uri {

    PrintLogs.printInfo(" -> writeBitmapToFile "
            +" -- "+bitmap.width
            +" -- "+bitmap.height)
    val name = String.format("blur-filter-output-%s.png", UUID.randomUUID().toString())
    val outputDir = File(applicationContext.filesDir, OUTPUT_PATH)
    if (!outputDir.exists()) {
        outputDir.mkdirs() // should succeed
    }
    val outputFile = File(outputDir, name)
    var out: FileOutputStream? = null
    try {
        out = FileOutputStream(outputFile)
        bitmap.compress(Bitmap.CompressFormat.PNG, 0 /* ignored for PNG */, out)
    } finally {
        out?.let {
            try {
                it.close()
            } catch (e: IOException) {
                PrintLogs.printE("Error --> writing bitmap "+e.message.toString())
            }
        }
    }
    return Uri.fromFile(outputFile)
}
