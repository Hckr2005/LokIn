package com.lokin.app.domain.repository

import com.lokin.app.data.local.entity.MealLogEntity
import kotlinx.coroutines.flow.Flow

interface MealRepository {
    fun observeDay(uid: String, dayStart: Long, dayEnd: Long): Flow<List<MealLogEntity>>
    fun observeDayCalories(uid: String, dayStart: Long, dayEnd: Long): Flow<Float>
    suspend fun insert(log: MealLogEntity)
    suspend fun delete(log: MealLogEntity)
}