package com.lokin.app.presentation.ui.streak

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokin.app.data.auth.AuthStateProvider
import com.lokin.app.domain.repository.StreakRepository
import com.lokin.app.util.Badge
import com.lokin.app.util.DateUtil
import com.lokin.app.util.StreakManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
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
    authState: AuthStateProvider
) : ViewModel() {

    val uiState: StateFlow<StreakUiState> = authState.uidFlow
        .filterNotNull()
        .flatMapLatest { uid ->
            DateUtil.todayStartFlow().flatMapLatest { start ->
                streakRepository.observe(uid).map { streak ->
                    val last = streak?.lastActiveDate ?: 0L
                    val alive = last >= start - DAY_MS
                    val current = if (alive) streak?.currentStreak ?: 0 else 0
                    StreakUiState(
                        currentStreak = current,
                        longestStreak = streak?.longestStreak ?: 0,
                        isActiveToday = last >= start,
                        unlockedBadges = StreakManager.badges(current)
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StreakUiState())
}