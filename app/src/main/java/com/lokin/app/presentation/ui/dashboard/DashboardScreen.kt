package com.lokin.app.presentation.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.lokin.app.presentation.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavHostController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    fun go(route: String) = navController.navigate(route) { launchSingleTop = true }

    Scaffold(topBar = {
        TopAppBar(title = {
            Text(if (state.name.isBlank()) "Trang chủ" else "Xin chào, ${state.name}")
        })
    }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // Banner hoàn thiện hồ sơ
            if (state.loaded && state.profileIncomplete) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth().clickable { go(Screen.Profile.route) }
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Hoàn thiện hồ sơ", fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer)
                        Text("Nhập chiều cao và cân nặng để tính BMI chính xác.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }

            // Nước uống
            DashCard(
                title = "Nước uống hôm nay",
                value = "${state.waterMl} / ${state.waterGoalMl} ml",
                progress = state.waterProgress,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onClick = { go(Screen.Water.route) }
            )

            // Vận động
            DashCard(
                title = "Vận động hôm nay",
                value = "${state.burnKcal.toInt()} / ${state.burnGoal} kcal",
                progress = state.burnProgress,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                onClick = { go(Screen.Exercise.route) }
            )

            // Dinh dưỡng
            val calorieOver = state.calorieProgress >= 1f
            val calorieContainer = when {
                calorieOver && state.calorieOverIsGood == true  -> Color(0xFF166534).copy(alpha = 0.15f)
                calorieOver && state.calorieOverIsGood == false -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.secondaryContainer
            }
            val calorieContent = when {
                calorieOver && state.calorieOverIsGood == true  -> Color(0xFF166534)
                calorieOver && state.calorieOverIsGood == false -> MaterialTheme.colorScheme.onErrorContainer
                else -> MaterialTheme.colorScheme.onSecondaryContainer
            }
            DashCard(
                title = "Dinh dưỡng hôm nay",
                value = "${state.caloriesToday.toInt()} / ${state.calorieGoal} kcal",
                progress = state.calorieProgress,
                containerColor = calorieContainer,
                contentColor = calorieContent,
                onClick = { go(Screen.Nutrition.route) }
            )

            // Cân nặng
            Card(
                modifier = Modifier.fillMaxWidth().clickable { go(Screen.Weight.route) },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Cân nặng", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        state.weightKg?.let { "${"%.1f".format(it)} kg" } ?: "Chưa có dữ liệu",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    state.bmi?.let {
                        Text("BMI ${"%.1f".format(it)} · ${state.bmiCategory}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Giấc ngủ
            Card(
                modifier = Modifier.fillMaxWidth().clickable { go(Screen.Sleep.route) },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Giấc ngủ đêm qua", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        state.sleepHours?.let {
                            "${"%.1f".format(it)} giờ · Chất lượng ${state.sleepQuality}/5"
                        } ?: "Chưa có dữ liệu",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text("Khuyến nghị ${state.sleepMin}–${state.sleepMax} giờ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Nhịp tim & huyết áp
            Card(
                modifier = Modifier.fillMaxWidth().clickable { go(Screen.Vitals.route) },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Nhịp tim & huyết áp", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column {
                            Text(
                                state.heartRate?.let { "$it lần/phút" } ?: "--",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (state.heartRateIsWarning)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurface
                            )
                            if (state.heartRateLabel.isNotBlank())
                                Text(state.heartRateLabel, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column {
                            Text(
                                if (state.systolic != null) "${state.systolic}/${state.diastolic} mmHg" else "--",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (state.bpIsWarning)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurface
                            )
                            if (state.bpLabel.isNotBlank())
                                Text(state.bpLabel, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // 2 nút hành động
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { go(Screen.History.route) },
                    modifier = Modifier.weight(1f)
                ) { Text("Lịch sử") }

                OutlinedButton(
                    onClick = { go(Screen.Goals.route) },
                    modifier = Modifier.weight(1f)
                ) { Text("Mục tiêu") }
                OutlinedButton(onClick = { go(Screen.Streaks.route) }, modifier = Modifier.weight(1f)) {
                    Text("🔥 Streak")
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DashCard(
    title: String,
    value: String,
    progress: Float,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = contentColor)
            Text(value, style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = contentColor)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = contentColor,
                trackColor = contentColor.copy(alpha = 0.2f)
            )
        }
    }
}