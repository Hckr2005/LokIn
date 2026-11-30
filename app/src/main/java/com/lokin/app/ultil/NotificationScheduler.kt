package com.lokin.app.util

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.lokin.app.data.preferences.NotifSettings
import com.lokin.app.worker.ExerciseReminderWorker
import com.lokin.app.worker.SleepReminderWorker
import com.lokin.app.worker.StreakMidnightWorker
import com.lokin.app.worker.StreakReminderWorker
import com.lokin.app.worker.WaterReminderWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt
import kotlin.random.Random

@Singleton
class NotificationScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val wm: WorkManager get() = WorkManager.getInstance(context)

    fun scheduleAll(settings: NotifSettings) {
        scheduleWater(settings)
        scheduleExercise(settings)
        scheduleSleep(settings)
    }

    fun scheduleWater(s: NotifSettings) = schedulePeriodic<WaterReminderWorker>(
        WaterReminderWorker.TAG, s.waterEnabled, s.waterHour, s.waterMinute
    )

    fun scheduleExercise(s: NotifSettings) = schedulePeriodic<ExerciseReminderWorker>(
        ExerciseReminderWorker.TAG, s.exerciseEnabled, s.exerciseHour, s.exerciseMinute
    )

    fun scheduleSleep(s: NotifSettings) = schedulePeriodic<SleepReminderWorker>(
        SleepReminderWorker.TAG, s.sleepEnabled, s.sleepHour, s.sleepMinute
    )

    fun scheduleStreakMidnight() {
        wm.enqueueUniquePeriodicWork(
            StreakMidnightWorker.TAG,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicAt<StreakMidnightWorker>(0, 1, StreakMidnightWorker.TAG)
        )
    }

    fun scheduleTodayStreakReminders(force: Boolean = false) {
        val prefs = context.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
        val dayStart = DateUtil.todayStart()
        if (!force && prefs.getLong(KEY_STREAK_DAY, -1L) == dayStart) return
        prefs.edit().putLong(KEY_STREAK_DAY, dayStart).apply()

        wm.cancelAllWorkByTag(StreakReminderWorker.TAG)

        val now = System.currentTimeMillis()
        val midnight = DateUtil.todayEnd()
        val from = maxOf(dayStart + 7 * HOUR_MS, now + MIN_MS)
        val to = dayStart + 23 * HOUR_MS + 30 * MIN_MS
        if (from >= to) return

        List(REMINDERS_PER_DAY) { from + ((to - from) * sqrt(Random.nextDouble())).toLong() }
            .sorted()
            .forEach { fireAt ->
                val urgency = NotificationMessages.streakUrgencyLevel((midnight - fireAt) / MIN_MS)
                wm.enqueue(
                    OneTimeWorkRequestBuilder<StreakReminderWorker>()
                        .setInitialDelay(fireAt - now, TimeUnit.MILLISECONDS)
                        .setInputData(workDataOf(StreakReminderWorker.KEY_URGENCY to urgency))
                        .addTag(StreakReminderWorker.TAG)
                        .build()
                )
            }
    }

    private inline fun <reified W : ListenableWorker> schedulePeriodic(
        tag: String,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ) {
        if (!enabled) {
            wm.cancelUniqueWork(tag)
            return
        }
        wm.enqueueUniquePeriodicWork(
            tag,
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            periodicAt<W>(hour, minute, tag)
        )
    }

    private inline fun <reified W : ListenableWorker> periodicAt(
        hour: Int,
        minute: Int,
        tag: String
    ): PeriodicWorkRequest =
        PeriodicWorkRequestBuilder<W>(24, TimeUnit.HOURS)
            .setInitialDelay(delayUntil(hour, minute), TimeUnit.MILLISECONDS)
            .addTag(tag)
            .build()

    private fun delayUntil(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target <= now) target.add(Calendar.DAY_OF_YEAR, 1)
        return target.timeInMillis - now.timeInMillis
    }

    private companion object {
        const val STATE_PREFS = "notif_state"
        const val KEY_STREAK_DAY = "streak_scheduled_day"
        const val REMINDERS_PER_DAY = 10
        const val HOUR_MS = 3_600_000L
        const val MIN_MS = 60_000L
    }
}