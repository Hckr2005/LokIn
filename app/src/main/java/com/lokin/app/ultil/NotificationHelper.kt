package com.lokin.app.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.lokin.app.MainActivity
import com.lokin.app.R

object NotificationHelper {

    const val CHANNEL_WATER    = "lokin_water"
    const val CHANNEL_EXERCISE = "lokin_exercise"
    const val CHANNEL_SLEEP    = "lokin_sleep"
    const val CHANNEL_STREAK   = "lokin_streak"

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        listOf(
            NotificationChannel(CHANNEL_WATER,    "Nhắc uống nước",    NotificationManager.IMPORTANCE_DEFAULT),
            NotificationChannel(CHANNEL_EXERCISE, "Nhắc vận động",     NotificationManager.IMPORTANCE_DEFAULT),
            NotificationChannel(CHANNEL_SLEEP,    "Nhắc giờ ngủ",      NotificationManager.IMPORTANCE_DEFAULT),
            NotificationChannel(CHANNEL_STREAK,   "Streak & Huy hiệu", NotificationManager.IMPORTANCE_HIGH)
        ).forEach { manager.createNotificationChannel(it) }
    }

    fun send(context: Context, channelId: String, notifId: Int, title: String, body: String) {
        val pi = PendingIntent.getActivity(
            context, notifId,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .notify(notifId, notif)
    }
}