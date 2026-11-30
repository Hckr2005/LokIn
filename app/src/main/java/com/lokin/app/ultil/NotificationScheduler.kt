package com.lokin.app.util

import android.content.Context
import androidx.work.*
import com.lokin.app.data.preferences.NotifSettings
import com.lokin.app.worker.*
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class NotificationScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val wm = WorkManager.getInstance(context)

    fun scheduleAll(settings: NotifSettings) {
        scheduleWater(settings)
        scheduleExercise(settings)
        scheduleSleep(settings)
    }

    fun scheduleWater(s: NotifSettings) {
        wm.cancelAllWorkByTag(WaterReminderWorker.TAG)
        if (!s.waterEnabled) return
        wm.enqueueUniquePeriodicWork(
            WaterReminderWorker.TAG, ExistingPeriodicWorkPolicy.UPDATE,
            periodicAt(s.waterHour, s.waterMinute, WaterReminderWorker.TAG)
        )
    }

    fun scheduleExercise(s: NotifSettings) {
        wm.cancelAllWorkByTag(ExerciseReminderWorker.TAG)
        if (!s.exerciseEnabled) return
        wm.enqueueUniquePeriodicWork(
            ExerciseReminderWorker.TAG, ExistingPeriodicWorkPolicy.UPDATE,
            periodicAt(s.exerciseHour, s.exerciseMinute, ExerciseReminderWorker.TAG)
        )
    }

    fun scheduleSleep(s: NotifSettings) {
        wm.cancelAllWorkByTag(SleepReminderWorker.TAG)
        if (!s.sleepEnabled) return
        wm.enqueueUniquePeriodicWork(
            SleepReminderWorker.TAG, ExistingPeriodicWorkPolicy.UPDATE,
            periodicAt(s.sleepHour, s.sleepMinute, SleepReminderWorker.TAG)
        )
    }

    /** Khởi động worker lúc nửa đêm (chạy 1 lần khi app mở lần đầu). */
    fun scheduleStreakMidnight() {
        wm.enqueueUniquePeriodicWork(
            StreakMidnightWorker.TAG, ExistingPeriodicWorkPolicy.KEEP,
            periodicAt(0, 1, StreakMidnightWorker.TAG)
        )
    }

    /** Lên lịch 10 thông báo streak ngẫu nhiên trong ngày (7:00–23:30). */
    fun scheduleTodayStreakReminders() {
        wm.cancelAllWorkByTag(StreakReminderWorker.TAG)

        val now        = System.currentTimeMillis()
        val todayStart = DateUtil.todayStart()
        val start7am   = todayStart + 7 * 3600_000L
        val end1130pm  = todayStart + (23 * 60 + 30) * 60_000L
        val midnight   = DateUtil.todayEnd()

        (1..10)
            .map { Random.nextLong(start7am, end1130pm) }
            .filter { it > now + 60_000L }   // chỉ giữ thời điểm tương lai
            .sorted()
            .forEach { fireAt ->
                val delay   = fireAt - now
                val urgency = NotificationMessages.streakUrgencyLevel((midnight - fireAt) / 60_000L)
                wm.enqueue(
                    OneTimeWorkRequestBuilder<StreakReminderWorker>()
                        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                        .setInputData(workDataOf(StreakReminderWorker.KEY_URGENCY to urgency))
                        .addTag(StreakReminderWorker.TAG)
                        .build()
                )
            }
    }

    // --- helpers ---

    private inline fun <reified W : ListenableWorker> periodicAt(
        hour: Int, minute: Int, tag: String
    ): PeriodicWorkRequest =
        PeriodicWorkRequestBuilder<W>(24, TimeUnit.HOURS)
            .setInitialDelay(delayUntil(hour, minute), TimeUnit.MILLISECONDS)
            .addTag(tag)
            .build()

    private fun delayUntil(hour: Int, minute: Int): Long {
        val now    = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target <= now) target.add(Calendar.DAY_OF_YEAR, 1)
        return target.timeInMillis - now.timeInMillis
    }
}