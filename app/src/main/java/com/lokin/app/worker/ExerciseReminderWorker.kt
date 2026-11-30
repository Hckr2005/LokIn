package com.lokin.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.lokin.app.util.NotificationHelper
import com.lokin.app.util.NotificationMessages
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ExerciseReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        NotificationHelper.send(
            applicationContext, NotificationHelper.CHANNEL_EXERCISE, NOTIF_ID,
            "LokIn – Nhắc vận động",
            NotificationMessages.random(NotificationMessages.exercise)
        )
        return Result.success()
    }
    companion object { const val NOTIF_ID = 1002; const val TAG = "exercise_reminder" }
}