package com.lokin.app.presentation.ui.streak

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokin.app.data.auth.AuthStateProvider
import com.lokin.app.data.local.entity.StreakEntity
import com.lokin.app.domain.repository.*
import com.lokin.app.util.Badge
import com.lokin.app.util.DateUtil
import com.lokin.app.util.StreakManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val DAY_MS = 24 * 60 * 60 * 1000L

data class StreakUiState(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val isActiveToday: Boolean = false,
    val unlockedBadges: List<Badge> = emptyList(),
    val allBadges: List<Badge> = StreakManager.BADGES
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StreakViewModel @Inject constructor(
    private val streakRepository: StreakRepository,
    private val waterRepository: WaterRepository,
    private val exerciseRepository: ExerciseRepository,
    private val weightRepository: WeightRepository,
    private val authState: AuthStateProvider
) : ViewModel() {

    val uiState: StateFlow<StreakUiState> = authState.uidFlow
        .filterNotNull()
        .flatMapLatest { uid ->
            DateUtil.todayStartFlow().flatMapLatest { start ->
                combine(
                    streakRepository.observe(uid),
                    waterRepository.observeDayTotal(uid, start, start + DAY_MS),
                    exerciseRepository.observeDayCalories(uid, start, start + DAY_MS),
                    weightRepository.observeSince(uid, start)
                ) { streak, water, burn, weights ->
                    // Active hôm nay nếu có ít nhất 1 loại dữ liệu
                    val activeToday = water > 0 || burn > 0f || weights.isNotEmpty()

                    // Tự động cập nhật streak nếu hôm nay active
                    if (activeToday) {
                        val updated = StreakManager.update(streak, uid)
                        if (updated != streak) {
                            viewModelScope.launch { streakRepository.upsert(updated) }
                        }
                    }

                    val current = streak?.currentStreak ?: 0
                    val longest = streak?.longestStreak ?: 0

                    StreakUiState(
                        currentStreak = if (activeToday) maxOf(current, 1) else current,
                        longestStreak = longest,
                        isActiveToday = activeToday,
                        unlockedBadges = StreakManager.badges(
                            if (activeToday) maxOf(current, 1) else current
                        )
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StreakUiState())
}