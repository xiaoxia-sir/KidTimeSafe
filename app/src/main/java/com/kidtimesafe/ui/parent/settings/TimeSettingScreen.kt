package com.kidtimesafe.ui.parent.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeSettingScreen(
    onBack: () -> Unit,
    viewModel: TimeSettingViewModel = hiltViewModel()
) {
    val dailyLimit by viewModel.dailyLimitMinutes.collectAsState()
    val saved by viewModel.saved.collectAsState()

    LaunchedEffect(saved) { if (saved) onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("时长设置") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.save() }) { Text("保存") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text("每日使用上限", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)

            Column {
                Text(
                    text = "${dailyLimit}分钟 (${dailyLimit / 60}小时${dailyLimit % 60}分钟)",
                    style = MaterialTheme.typography.bodyLarge
                )
                Slider(
                    value = dailyLimit.toFloat(),
                    onValueChange = { viewModel.setDailyLimit(it.toInt()) },
                    valueRange = 15f..480f,
                    steps = 30,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("15分钟", style = MaterialTheme.typography.labelSmall)
                    Text("8小时", style = MaterialTheme.typography.labelSmall)
                }
            }

            HorizontalDivider()

            // 常用快捷设置
            Text("快捷设置", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(30 to "30分钟", 60 to "1小时", 120 to "2小时", 180 to "3小时").forEach { (minutes, label) ->
                    OutlinedButton(
                        onClick = { viewModel.setDailyLimit(minutes) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Text(
                    text = "提示：每日上限指孩子当天可以使用设备的最长累计时间。到达上限后设备将自动锁定，直到次日重置。",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
