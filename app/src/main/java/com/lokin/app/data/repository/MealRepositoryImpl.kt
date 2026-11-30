package com.lokin.app.data.repository

import com.lokin.app.data.local.dao.MealLogDao
import com.lokin.app.data.local.entity.MealLogEntity
import com.lokin.app.domain.repository.MealRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import com.lokin.app.domain.streak.StreakTracker

class MealRepositoryImpl @Inject constructor(
    private val dao: MealLogDao,
    private val streakTracker: StreakTracker
) : MealRepository {
    override fun observeDay(uid: String, dayStart: Long, dayEnd: Long): Flow<List<MealLogEntity>> =
        dao.observeDay(uid, dayStart, dayEnd)
    override fun observeDayCalories(uid: String, dayStart: Long, dayEnd: Long): Flow<Float> =
        dao.observeDayCalories(uid, dayStart, dayEnd)
    override suspend fun insert(log: MealLogEntity) {
        dao.insert(log)
        streakTracker.markActive(log.uid)
    }
    override suspend fun delete(log: MealLogEntity) = dao.delete(log)
}