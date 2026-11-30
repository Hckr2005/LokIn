package com.lokin.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.lokin.app.util.NotificationHelper
import com.lokin.app.util.NotificationMessages
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class WaterReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        NotificationHelper.send(
            applicationContext, NotificationHelper.CHANNEL_WATER, NOTIF_ID,
            "LokIn – Nhắc uống nước",
            NotificationMessages.random(NotificationMessages.water)
        )
        return Result.success()
    }
    companion object { const val NOTIF_ID = 1001; const val TAG = "water_reminder" }
}