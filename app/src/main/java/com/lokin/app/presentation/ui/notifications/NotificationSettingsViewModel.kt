package com.lokin.app.presentation.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokin.app.data.preferences.NotifSettings
import com.lokin.app.data.preferences.NotificationPreferences
import com.lokin.app.util.NotificationScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationSettingsViewModel @Inject constructor(
    private val prefs: NotificationPreferences,
    private val scheduler: NotificationScheduler
) : ViewModel() {

    val settings: StateFlow<NotifSettings> = prefs.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotifSettings())

    fun save(s: NotifSettings) {
        viewModelScope.launch {
            prefs.save(s)
            scheduler.scheduleAll(s)
        }
    }
}