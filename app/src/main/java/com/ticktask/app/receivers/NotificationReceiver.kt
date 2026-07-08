package com.ticktask.app.receivers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.ticktask.app.R
import com.ticktask.app.activities.MainActivity
import com.ticktask.app.database.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.*

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val dbHelper = DatabaseHelper(context)
        val tasks = dbHelper.getAllTasks()
        val today = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))

        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)

        for (task in tasks) {
            if (task.status == "Selesai") continue

            val deadlineParts = task.deadline.split(", ")
            val dateStr = if (deadlineParts.size > 1) deadlineParts[0] else task.deadline
            val deadlineDate = try {
                val df = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
                df.parse(dateStr)
            } catch (e: Exception) {
                null
            }

            if (deadlineDate == null) continue

            val deadlineCal = Calendar.getInstance()
            deadlineCal.time = deadlineDate
            deadlineCal.set(Calendar.HOUR_OF_DAY, 0)
            deadlineCal.set(Calendar.MINUTE, 0)
            deadlineCal.set(Calendar.SECOND, 0)
            deadlineCal.set(Calendar.MILLISECOND, 0)

            val diffMillis = deadlineCal.timeInMillis - today.timeInMillis
            val diffDays = (diffMillis / (1000 * 60 * 60 * 24)).toInt()

            val shouldNotify = when (task.prioritas) {
                "Tinggi" -> diffDays <= 2 && diffDays >= 0
                else -> diffDays <= 1 && diffDays >= 0
            }

            if (shouldNotify) {
                val timeStr = task.deadline.split(", ").getOrNull(1) ?: "23:59"
                val msg = when {
                    diffDays == 0 -> "Deadline hari ini • $timeStr"
                    diffDays == 1 -> "Besok deadline • $timeStr"
                    else -> "$diffDays hari lagi • $timeStr"
                }
                val timestamp = SimpleDateFormat("HH:mm", Locale("id", "ID")).format(Date())

                dbHelper.insertNotification(
                    task.id,
                    task.namaTugas,
                    msg,
                    timestamp
                )

                sendNotification(context, task.namaTugas, msg)
            }
        }
    }

    private fun sendNotification(context: Context, title: String, message: String) {
        val channelId = "deadline_channel"
        val notificationId = System.currentTimeMillis().toInt()

        val intent = Intent(context, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Pengingat Deadline",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        manager.notify(notificationId, builder.build())
    }
}