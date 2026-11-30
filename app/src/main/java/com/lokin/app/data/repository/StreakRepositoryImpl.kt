package com.lokin.app.data.repository

import com.lokin.app.data.local.dao.StreakDao
import com.lokin.app.data.local.entity.StreakEntity
import com.lokin.app.domain.repository.StreakRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StreakRepositoryImpl @Inject constructor(
    private val dao: StreakDao
) : StreakRepository {
    override fun observe(uid: String): Flow<StreakEntity?> = dao.observe(uid)
    override suspend fun upsert(streak: StreakEntity) = dao.upsert(streak)
}