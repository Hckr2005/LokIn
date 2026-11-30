package com.lokin.app.presentation.ui.notifications

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lokin.app.data.preferences.NotifSettings
import android.content.Intent
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    onBack: () -> Unit,
    viewModel: NotificationSettingsViewModel = hiltViewModel()
) {
    val saved by viewModel.settings.collectAsState()
    val context = LocalContext.current

    // Local draft state
    var waterEnabled   by remember(saved) { mutableStateOf(saved.waterEnabled) }
    var waterHour      by remember(saved) { mutableStateOf(saved.waterHour) }
    var waterMinute    by remember(saved) { mutableStateOf(saved.waterMinute) }
    var exEnabled      by remember(saved) { mutableStateOf(saved.exerciseEnabled) }
    var exHour         by remember(saved) { mutableStateOf(saved.exerciseHour) }
    var exMinute       by remember(saved) { mutableStateOf(saved.exerciseMinute) }
    var sleepEnabled   by remember(saved) { mutableStateOf(saved.sleepEnabled) }
    var sleepHour      by remember(saved) { mutableStateOf(saved.sleepHour) }
    var sleepMinute    by remember(saved) { mutableStateOf(saved.sleepMinute) }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Thông báo nhắc nhở") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại")
                }
            }
        )
    }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // Nước
            ReminderRow(
                icon = "💧",
                label = "Nhắc uống nước",
                enabled = waterEnabled,
                hour = waterHour,
                minute = waterMinute,
                onToggle = { waterEnabled = it },
                onTimeChange = { h, m -> waterHour = h; waterMinute = m }
            )

            HorizontalDivider()

            // Vận động
            ReminderRow(
                icon = "🏃",
                label = "Nhắc vận động",
                enabled = exEnabled,
                hour = exHour,
                minute = exMinute,
                onToggle = { exEnabled = it },
                onTimeChange = { h, m -> exHour = h; exMinute = m }
            )

            HorizontalDivider()

            // Ngủ
            ReminderRow(
                icon = "😴",
                label = "Nhắc giờ ngủ",
                enabled = sleepEnabled,
                hour = sleepHour,
                minute = sleepMinute,
                onToggle = { sleepEnabled = it },
                onTimeChange = { h, m -> sleepHour = h; sleepMinute = m }
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    viewModel.save(
                        NotifSettings(
                            waterEnabled    = waterEnabled,
                            waterHour       = waterHour,
                            waterMinute     = waterMinute,
                            exerciseEnabled = exEnabled,
                            exerciseHour    = exHour,
                            exerciseMinute  = exMinute,
                            sleepEnabled    = sleepEnabled,
                            sleepHour       = sleepHour,
                            sleepMinute     = sleepMinute
                        )
                    )
                    if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                        onBack()
                    } else {
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Lưu cài đặt") }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ReminderRow(
    icon: String, label: String,
    enabled: Boolean, hour: Int, minute: Int,
    onToggle: (Boolean) -> Unit,
    onTimeChange: (Int, Int) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$icon $label", style = MaterialTheme.typography.titleSmall)
            Switch(checked = enabled, onCheckedChange = onToggle)
        }
        if (enabled) {
            TextButton(onClick = { showPicker = true }) {
                Text("Giờ nhắc: %02d:%02d".format(hour, minute))
            }
        }
    }

    if (showPicker) {
        TimePickerDialog(
            initialHour = hour,
            initialMinute = minute,
            onDismiss = { showPicker = false },
            onConfirm = { h, m -> onTimeChange(h, m); showPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialHour: Int, initialMinute: Int,
    onDismiss: () -> Unit, onConfirm: (Int, Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn giờ") },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour, state.minute) }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Huỷ") }
        }
    )
}