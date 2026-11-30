package com.lokin.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lokin.app.data.auth.AuthStateProvider
import com.lokin.app.domain.streak.StreakTracker
import com.lokin.app.util.NotificationHelper
import com.lokin.app.util.NotificationMessages
import com.lokin.app.util.NotificationScheduler
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class StreakMidnightWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val streakTracker: StreakTracker,
    private val authState: AuthStateProvider,
    private val scheduler: NotificationScheduler
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        authState.currentUid?.let { uid ->
            val lostDays = streakTracker.settleBrokenStreak(uid)
            if (lostDays > 0) {
                NotificationHelper.send(
                    applicationContext, NotificationHelper.CHANNEL_STREAK, NOTIF_ID,
                    "LokIn – Streak kết thúc",
                    NotificationMessages.streakGoodbye(lostDays)
                )
            }
        }
        scheduler.scheduleTodayStreakReminders(force = true)
        return Result.success()
    }

    companion object {
        const val TAG = "streak_midnight"
        const val NOTIF_ID = 3001
    }
}