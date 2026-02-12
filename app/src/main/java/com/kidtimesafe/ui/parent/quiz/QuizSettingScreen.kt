package com.kidtimesafe.ui.parent.quiz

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
fun QuizSettingScreen(
    onBack: () -> Unit,
    viewModel: QuizSettingViewModel = hiltViewModel()
) {
    val unlockMode by viewModel.unlockMode.collectAsState()
    val ageGroup by viewModel.ageGroup.collectAsState()
    val questionTypes by viewModel.questionTypes.collectAsState()
    val questionCount by viewModel.questionCount.collectAsState()
    val difficulty by viewModel.difficulty.collectAsState()
    val quizMinutes by viewModel.quizFixedMinutes.collectAsState()
    val saved by viewModel.saved.collectAsState()

    LaunchedEffect(saved) { if (saved) onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("答题设置") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ===== 解锁模式 =====
            SectionTitle("解锁模式")
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = unlockMode == "quiz", onClick = { viewModel.setUnlockMode("quiz") })
                Text("快速答题", modifier = Modifier.padding(end = 24.dp))
                RadioButton(selected = unlockMode == "exam", onClick = { viewModel.setUnlockMode("exam") })
                Text("试卷模式")
            }

            HorizontalDivider()

            // ===== 快速答题设置(仅 quiz 模式下显示) =====
            if (unlockMode == "quiz") {
                SectionTitle("年龄段")
                SingleChoiceRow(
                    options = listOf("3-6" to "3-6岁", "7-9" to "7-9岁", "10-12" to "10-12岁"),
                    selected = ageGroup,
                    onSelect = { viewModel.setAgeGroup(it) }
                )

                SectionTitle("题目类型（可多选）")
                MultiChoiceRow(
                    options = listOf("math" to "数学", "chinese" to "语文", "english" to "英语"),
                    selected = questionTypes,
                    onToggle = { viewModel.toggleQuestionType(it) }
                )

                SectionTitle("难度")
                SingleChoiceRow(
                    options = listOf("basic" to "基础", "advanced" to "进阶"),
                    selected = difficulty,
                    onSelect = { viewModel.setDifficulty(it) }
                )

                SectionTitle("每次答题数量")
                SliderWithLabel(
                    value = questionCount.toFloat(),
                    valueRange = 3f..20f,
                    steps = 16,
                    label = "${questionCount}题",
                    onValueChange = { viewModel.setQuestionCount(it.toInt()) }
                )

                SectionTitle("答对后奖励时长")
                SliderWithLabel(
                    value = quizMinutes.toFloat(),
                    valueRange = 5f..120f,
                    steps = 22,
                    label = "${quizMinutes}分钟",
                    onValueChange = { viewModel.setQuizFixedMinutes(it.toInt()) }
                )
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        text = "试卷模式下，请在「试卷管理」中创建试卷，并在「分数规则」中设定分数对应时长。",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun SingleChoiceRow(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        options.forEach { (key, label) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                RadioButton(selected = selected == key, onClick = { onSelect(key) })
                Text(label)
            }
        }
    }
}

@Composable
private fun MultiChoiceRow(
    options: List<Pair<String, String>>,
    selected: Set<String>,
    onToggle: (String) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        options.forEach { (key, label) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Checkbox(checked = selected.contains(key), onCheckedChange = { onToggle(key) })
                Text(label)
            }
        }
    }
}

@Composable
private fun SliderWithLabel(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    label: String,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
