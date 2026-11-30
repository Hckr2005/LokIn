package com.lokin.app.presentation.ui.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokin.app.data.auth.AuthStateProvider
import com.lokin.app.data.local.entity.MealLogEntity
import com.lokin.app.domain.repository.MealRepository
import com.lokin.app.domain.repository.UserRepository
import com.lokin.app.domain.repository.WeightRepository
import com.lokin.app.util.DateUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val DAY_MS = 24 * 60 * 60 * 1000L

data class NutritionUiState(
    val meals: List<MealLogEntity> = emptyList(),
    val totalCalories: Float = 0f,
    val totalProtein: Float = 0f,
    val totalCarb: Float = 0f,
    val totalFat: Float = 0f,
    val calorieGoal: Int = 2000,
    val progress: Float = 0f,
    val calorieOverIsGood: Boolean? = null,  // ← THÊM
    val isOverGoal: Boolean = false
) {
    val byType: Map<String, List<MealLogEntity>>
        get() = meals.groupBy { it.mealType }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NutritionViewModel @Inject constructor(
    private val mealRepository: MealRepository,
    private val userRepository: UserRepository,
    private val authState: AuthStateProvider,
    private val weightRepository: WeightRepository,
) : ViewModel() {

    val uiState: StateFlow<NutritionUiState> = authState.uidFlow
        .filterNotNull()
        .flatMapLatest { uid ->
            DateUtil.todayStartFlow().flatMapLatest { start ->
                combine(
                    mealRepository.observeDay(uid, start, start + DAY_MS),
                    userRepository.observeUser(uid),
                    weightRepository.observeSince(uid, DateUtil.weeksAgo(12))  // ← THÊM
                ) { meals, user, weightLogs ->
                    val goal = (user?.dailyCalorieGoal ?: 2000).coerceAtLeast(1)
                    val totalCal = meals.sumOf { it.calories.toDouble() }.toFloat()

                    val goalW = user?.goalWeightKg ?: 0f
                    val curW  = weightLogs.lastOrNull()?.weightKg ?: user?.weightKg?.takeIf { it > 0f } ?: 0f
                    val calorieOverIsGood: Boolean? = when {
                        goalW <= 0f || curW <= 0f -> null
                        goalW > curW -> true
                        goalW < curW -> false
                        else -> null
                    }

                    NutritionUiState(
                        meals = meals,
                        totalCalories = totalCal,
                        totalProtein = meals.sumOf { it.proteinG.toDouble() }.toFloat(),
                        totalCarb = meals.sumOf { it.carbG.toDouble() }.toFloat(),
                        totalFat = meals.sumOf { it.fatG.toDouble() }.toFloat(),
                        calorieGoal = goal,
                        progress = (totalCal / goal).coerceIn(0f, 1f),
                        calorieOverIsGood = calorieOverIsGood,
                        isOverGoal = totalCal >= goal
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NutritionUiState())

    fun addMeal(
        mealType: String, foodName: String,
        calories: Float, protein: Float, carb: Float, fat: Float
    ) {
        val uid = authState.currentUid ?: return
        viewModelScope.launch {
            mealRepository.insert(
                MealLogEntity(
                    uid = uid,
                    date = System.currentTimeMillis(),
                    mealType = mealType,
                    foodName = foodName,
                    calories = calories,
                    proteinG = protein,
                    carbG = carb,
                    fatG = fat
                )
            )
        }
    }

    fun delete(log: MealLogEntity) {
        viewModelScope.launch { mealRepository.delete(log) }
    }
}