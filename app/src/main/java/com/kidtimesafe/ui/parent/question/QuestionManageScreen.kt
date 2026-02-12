package com.kidtimesafe.ui.parent.question

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kidtimesafe.data.db.entity.Question

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionManageScreen(
    onBack: () -> Unit,
    viewModel: QuestionManageViewModel = hiltViewModel()
) {
    val questions by viewModel.filteredQuestions.collectAsState()
    val filterType by viewModel.filterType.collectAsState()
    val showDialog by viewModel.showDialog.collectAsState()
    val editing by viewModel.editingQuestion.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("题库管理") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.openAddDialog() }) {
                Icon(Icons.Default.Add, contentDescription = "添加题目")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 类型筛选
            FilterChipRow(
                selected = filterType,
                onSelect = { viewModel.setFilterType(it) }
            )

            if (questions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("暂无题目，点击右下角添加", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(questions, key = { it.id }) { question ->
                        QuestionItem(
                            question = question,
                            onEdit = { viewModel.openEditDialog(question) },
                            onDelete = { viewModel.deleteQuestion(question) }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        QuestionEditDialog(
            question = editing,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { type, ageGroup, difficulty, content, options, answer ->
                viewModel.saveQuestion(type, ageGroup, difficulty, content, options, answer)
            }
        )
    }
}

@Composable
private fun FilterChipRow(selected: String?, onSelect: (String?) -> Unit) {
    val types = listOf(null to "全部", "math" to "数学", "chinese" to "语文", "english" to "英语")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        types.forEach { (key, label) ->
            FilterChip(
                selected = selected == key,
                onClick = { onSelect(key) },
                label = { Text(label) }
            )
        }
    }
}

@Composable
private fun QuestionItem(
    question: Question,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val typeLabel = when (question.type) {
        "math" -> "数学"
        "chinese" -> "语文"
        "english" -> "英语"
        else -> question.type
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AssistChip(
                    onClick = {},
                    label = { Text(typeLabel, style = MaterialTheme.typography.labelSmall) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${question.ageGroup}岁 · ${if (question.difficulty == "basic") "基础" else "进阶"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "编辑", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "删除", modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = question.content, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "答案: ${question.answer}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun QuestionEditDialog(
    question: Question?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var type by remember { mutableStateOf(question?.type ?: "math") }
    var ageGroup by remember { mutableStateOf(question?.ageGroup ?: "7-9") }
    var difficulty by remember { mutableStateOf(question?.difficulty ?: "basic") }
    var content by remember { mutableStateOf(question?.content ?: "") }
    var optionA by remember { mutableStateOf("") }
    var optionB by remember { mutableStateOf("") }
    var optionC by remember { mutableStateOf("") }
    var optionD by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf(question?.answer ?: "") }

    // 解析已有选项
    LaunchedEffect(question) {
        question?.options?.let { json ->
            val opts = json.removeSurrounding("[", "]")
                .split(",")
                .map { it.trim().removeSurrounding("\"") }
            if (opts.size >= 4) {
                optionA = opts[0]; optionB = opts[1]; optionC = opts[2]; optionD = opts[3]
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (question == null) "添加题目" else "编辑题目") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 类型选择
                Row {
                    listOf("math" to "数学", "chinese" to "语文", "english" to "英语").forEach { (k, l) ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 8.dp)) {
                            RadioButton(selected = type == k, onClick = { type = k })
                            Text(l, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                // 年龄段
                Row {
                    listOf("3-6", "7-9", "10-12").forEach { ag ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 8.dp)) {
                            RadioButton(selected = ageGroup == ag, onClick = { ageGroup = ag })
                            Text("${ag}岁", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                // 难度
                Row {
                    listOf("basic" to "基础", "advanced" to "进阶").forEach { (k, l) ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 8.dp)) {
                            RadioButton(selected = difficulty == k, onClick = { difficulty = k })
                            Text(l, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("题目内容") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optionA, onValueChange = { optionA = it }, label = { Text("选项 A") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optionB, onValueChange = { optionB = it }, label = { Text("选项 B") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optionC, onValueChange = { optionC = it }, label = { Text("选项 C") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optionD, onValueChange = { optionD = it }, label = { Text("选项 D") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("正确答案") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val optionsJson = "[\"$optionA\",\"$optionB\",\"$optionC\",\"$optionD\"]"
                    onSave(type, ageGroup, difficulty, content, optionsJson, answer)
                },
                enabled = content.isNotBlank() && answer.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
