package com.lokin.app.domain.streak

import com.lokin.app.domain.repository.StreakRepository
import com.lokin.app.util.DateUtil
import com.lokin.app.util.StreakManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

private const val DAY_MS = 24 * 60 * 60 * 1000L

@Singleton
class StreakTracker @Inject constructor(
    private val streakRepository: StreakRepository
) {
    private val mutex = Mutex()

    suspend fun markActive(uid: String) {
        mutex.withLock {
            val current = streakRepository.observe(uid).first()
            val updated = StreakManager.update(current, uid)
            if (updated != current) streakRepository.upsert(updated)
        }
    }

    suspend fun isActiveToday(uid: String): Boolean {
        val last = streakRepository.observe(uid).first()?.lastActiveDate ?: return false
        return last >= DateUtil.todayStart()
    }

    suspend fun settleBrokenStreak(uid: String): Int = mutex.withLock {
        val s = streakRepository.observe(uid).first() ?: return@withLock 0
        if (s.currentStreak <= 0) return@withLock 0
        if (s.lastActiveDate >= DateUtil.todayStart() - DAY_MS) return@withLock 0
        streakRepository.upsert(s.copy(currentStreak = 0))
        s.currentStreak
    }
}