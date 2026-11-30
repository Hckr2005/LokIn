package com.lokin.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.lokin.app.util.NotificationHelper
import com.lokin.app.util.NotificationMessages
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class StreakReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val urgency = inputData.getInt(KEY_URGENCY, 2)
        val messages = NotificationMessages.streak[urgency] ?: NotificationMessages.streak[2]!!
        NotificationHelper.send(
            applicationContext, NotificationHelper.CHANNEL_STREAK,
            NOTIF_ID_BASE + urgency,
            "LokIn – Streak 🔥",
            NotificationMessages.random(messages)
        )
        return Result.success()
    }
    companion object {
        const val TAG = "streak_reminder"
        const val KEY_URGENCY = "urgency"
        const val NOTIF_ID_BASE = 2000
    }
}