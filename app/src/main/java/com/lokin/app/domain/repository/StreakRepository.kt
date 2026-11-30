package com.lokin.app.domain.repository

import com.lokin.app.data.local.entity.StreakEntity
import kotlinx.coroutines.flow.Flow

interface StreakRepository {
    fun observe(uid: String): Flow<StreakEntity?>
    suspend fun upsert(streak: StreakEntity)
}