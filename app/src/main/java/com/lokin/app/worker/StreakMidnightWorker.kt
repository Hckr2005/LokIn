package com.lokin.app.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.lokin.app.data.auth.AuthStateProvider
import com.lokin.app.domain.repository.*
import com.lokin.app.util.*
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class StreakMidnightWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val waterRepository: WaterRepository,
    private val exerciseRepository: ExerciseRepository,
    private val weightRepository: WeightRepository,
    private val streakRepository: StreakRepository,
    private val authState: AuthStateProvider,
    private val scheduler: NotificationScheduler
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val uid = authState.currentUid ?: return Result.success()

        // Kiểm tra hôm qua (ngày vừa kết thúc)
        val todayStart     = DateUtil.todayStart()
        val yesterdayStart = todayStart - DAY_MS

        val water   = waterRepository.observeDayTotal(uid, yesterdayStart, todayStart).first()
        val burn    = exerciseRepository.observeDayCalories(uid, yesterdayStart, todayStart).first()
        val hasWeight = weightRepository.observeSince(uid, yesterdayStart).first()
            .any { it.date < todayStart }

        val wasActive = water > 0 || burn > 0f || hasWeight

        if (!wasActive) {
            val days = streakRepository.observe(uid).first()?.currentStreak ?: 0
            if (days > 0) {
                NotificationHelper.send(
                    applicationContext, NotificationHelper.CHANNEL_STREAK, NOTIF_ID,
                    "LokIn – Streak kết thúc",
                    NotificationMessages.streakGoodbye(days)
                )
            }
        }

        // Lên lịch 10 thông báo ngẫu nhiên cho ngày mới
        scheduler.scheduleTodayStreakReminders()

        return Result.success()
    }

    companion object {
        const val TAG = "streak_midnight"
        const val NOTIF_ID = 3001
        private const val DAY_MS = 24 * 60 * 60 * 1000L
    }
}