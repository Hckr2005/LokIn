package com.lokin.app.presentation.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokin.app.data.auth.AuthStateProvider
import com.lokin.app.domain.repository.*
import com.lokin.app.util.DateUtil
import com.lokin.app.util.SleepUtil
import com.lokin.app.util.VitalLevel
import com.lokin.app.util.VitalUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

private const val DAY_MS = 24 * 60 * 60 * 1000L

data class DashboardUiState(
    val loaded: Boolean = false,
    val name: String = "",
    val profileIncomplete: Boolean = false,
    val calorieOverIsGood: Boolean? = null,
    // Nước
    val waterMl: Int = 0,
    val waterGoalMl: Int = 2000,
    val waterProgress: Float = 0f,
    // Cân nặng
    val weightKg: Float? = null,
    val bmi: Float? = null,
    val bmiCategory: String = "",
    // Vận động
    val burnKcal: Float = 0f,
    val burnGoal: Int = 500,
    val burnProgress: Float = 0f,
    // Giấc ngủ
    val sleepHours: Float? = null,
    val sleepQuality: Int = 0,
    val sleepMin: Int = 7,
    val sleepMax: Int = 9,
    // Dinh dưỡng
    val caloriesToday: Float = 0f,
    val calorieGoal: Int = 2000,
    val calorieProgress: Float = 0f,
    // Nhịp tim & huyết áp
    val heartRate: Int? = null,
    val heartRateLabel: String = "",
    val heartRateIsWarning: Boolean = false,
    val systolic: Int? = null,
    val diastolic: Int? = null,
    val bpLabel: String = "",
    val bpIsWarning: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val weightRepository: WeightRepository,
    private val waterRepository: WaterRepository,
    private val exerciseRepository: ExerciseRepository,
    private val sleepRepository: SleepRepository,
    private val mealRepository: MealRepository,
    private val vitalRepository: VitalRepository,
    authState: AuthStateProvider
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = authState.uidFlow
        .filterNotNull()
        .flatMapLatest { uid ->
            DateUtil.todayStartFlow().flatMapLatest { start ->
                combine(
                    combine(
                        userRepository.observeUser(uid),
                        weightRepository.observeSince(uid, DateUtil.weeksAgo(12)),
                        waterRepository.observeDayTotal(uid, start, start + DAY_MS),
                        exerciseRepository.observeDayCalories(uid, start, start + DAY_MS),
                        sleepRepository.observeRecent(uid)
                    ) { user, logs, water, burn, sleeps -> listOf(user, logs, water, burn, sleeps) },
                    combine(
                        mealRepository.observeDayCalories(uid, start, start + DAY_MS),
                        vitalRepository.observeRecent(uid)
                    ) { cal, vitals -> listOf(cal, vitals) }
                ) { baseList, extraList ->
                    val user    = baseList[0] as? com.lokin.app.data.local.entity.UserEntity
                    @Suppress("UNCHECKED_CAST")
                    val logs    = baseList[1] as List<com.lokin.app.data.local.entity.WeightLogEntity>
                    val water   = baseList[2] as Int
                    val burn    = baseList[3] as Float
                    @Suppress("UNCHECKED_CAST")
                    val sleeps  = baseList[4] as List<com.lokin.app.data.local.entity.SleepLogEntity>
                    val calToday = extraList[0] as Float
                    @Suppress("UNCHECKED_CAST")
                    val vitals  = extraList[1] as List<com.lokin.app.data.local.entity.VitalLogEntity>

                    val weight   = logs.lastOrNull()?.weightKg ?: user?.weightKg?.takeIf { it > 0f }
                    val h        = user?.heightCm ?: 0f
                    val bmi      = if (weight != null && h > 0f) DateUtil.calcBmi(weight, h) else null
                    val waterGoal = (user?.dailyWaterGoalMl ?: 2000).coerceAtLeast(1)
                    val burnGoal  = (user?.dailyCalorieBurnGoal ?: 500).coerceAtLeast(1)
                    val calGoal   = (user?.dailyCalorieGoal ?: 2000).coerceAtLeast(1)
                    val goalW = user?.goalWeightKg ?: 0f
                    val curW  = weight ?: 0f
                    val calorieOverIsGood: Boolean? = when {
                        goalW <= 0f || curW <= 0f -> null
                        goalW > curW -> true
                        goalW < curW -> false
                        else -> null
                    }
                    val (sMin, sMax) = SleepUtil.recommended(user?.age ?: 0)
                    val lastSleep = sleeps.firstOrNull()

                    val latestHr = vitals.firstOrNull { it.heartRate != null }
                    val latestBp = vitals.firstOrNull { it.systolic != null && it.diastolic != null }
                    val hrStatus = latestHr?.heartRate?.let { VitalUtil.heartRate(it) }
                    val bpStatus = latestBp?.let { VitalUtil.bloodPressure(it.systolic!!, it.diastolic!!) }

                    DashboardUiState(
                        loaded = true,
                        name = user?.name ?: "",
                        profileIncomplete = user == null || h <= 0f || (user.weightKg) <= 0f,
                        waterMl = water,
                        waterGoalMl = waterGoal,
                        waterProgress = (water.toFloat() / waterGoal).coerceIn(0f, 1f),
                        weightKg = weight,
                        bmi = bmi,
                        bmiCategory = bmi?.let { DateUtil.bmiCategory(it) } ?: "",
                        burnKcal = burn,
                        burnGoal = burnGoal,
                        burnProgress = (burn / burnGoal).coerceIn(0f, 1f),
                        sleepHours = lastSleep?.let { SleepUtil.hours(it) },
                        sleepQuality = lastSleep?.quality ?: 0,
                        sleepMin = sMin,
                        sleepMax = sMax,
                        caloriesToday = calToday,
                        calorieGoal = calGoal,
                        calorieProgress = (calToday / calGoal).coerceIn(0f, 1f),
                        heartRate = latestHr?.heartRate,
                        heartRateLabel = hrStatus?.label ?: "",
                        heartRateIsWarning = hrStatus != null && hrStatus.level != VitalLevel.NORMAL,
                        systolic = latestBp?.systolic,
                        diastolic = latestBp?.diastolic,
                        bpLabel = bpStatus?.label ?: "",
                        bpIsWarning = bpStatus != null && bpStatus.level != VitalLevel.NORMAL,
                        calorieOverIsGood = calorieOverIsGood
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState())
}