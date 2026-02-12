package com.kidtimesafe.ui.parent.rule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreRuleScreen(
    onBack: () -> Unit,
    viewModel: ScoreRuleViewModel = hiltViewModel()
) {
    val rules by viewModel.rules.collectAsState()
    val saved by viewModel.saved.collectAsState()

    LaunchedEffect(saved) { if (saved) onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("分数-时长规则") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.save() }) { Text("保存") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.addRule() }) {
                Icon(Icons.Default.Add, contentDescription = "添加规则")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "设定分数区间对应的奖励时长（分钟）",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            itemsIndexed(rules) { index, rule ->
                RuleItem(
                    index = index,
                    minScore = rule.minScore,
                    maxScore = rule.maxScore,
                    minutes = rule.rewardMinutes,
                    onUpdate = { min, max, m -> viewModel.updateRule(index, min, max, m) },
                    onDelete = { viewModel.removeRule(index) }
                )
            }
        }
    }
}

@Composable
private fun RuleItem(
    index: Int,
    minScore: Int,
    maxScore: Int,
    minutes: Int,
    onUpdate: (Int, Int, Int) -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("规则 ${index + 1}", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "删除", modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = minScore.toString(),
                    onValueChange = { it.toIntOrNull()?.let { v -> onUpdate(v, maxScore, minutes) } },
                    label = { Text("最低分") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Text("~")
                OutlinedTextField(
                    value = maxScore.toString(),
                    onValueChange = { it.toIntOrNull()?.let { v -> onUpdate(minScore, v, minutes) } },
                    label = { Text("最高分") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Text("→")
                OutlinedTextField(
                    value = minutes.toString(),
                    onValueChange = { it.toIntOrNull()?.let { v -> onUpdate(minScore, maxScore, v) } },
                    label = { Text("分钟") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
