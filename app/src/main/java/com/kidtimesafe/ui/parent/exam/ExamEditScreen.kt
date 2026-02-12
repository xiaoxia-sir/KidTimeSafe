package com.kidtimesafe.ui.parent.exam

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
fun ExamEditScreen(
    examId: Long,
    onBack: () -> Unit,
    viewModel: ExamViewModel = hiltViewModel()
) {
    val exam by viewModel.currentExam.collectAsState()
    val questions by viewModel.examQuestions.collectAsState()
    val saved by viewModel.saved.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(examId) { viewModel.loadExam(examId) }
    LaunchedEffect(saved) { if (saved) onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("编辑试卷") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.saveExam() }) { Text("保存") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "添加题目")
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
            // 试卷基本信息
            item {
                OutlinedTextField(
                    value = exam?.title ?: "",
                    onValueChange = { viewModel.updateExamTitle(it) },
                    label = { Text("试卷名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = (exam?.totalScore ?: 100).toString(),
                    onValueChange = { it.toIntOrNull()?.let { s -> viewModel.updateExamTotalScore(s) } },
                    label = { Text("满分") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                HorizontalDivider()
                Text(
                    "题目列表（${questions.size}题）",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // 题目列表
            itemsIndexed(questions) { index, q ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${index + 1}. ${q.content}", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "答案: ${q.answer}  (${q.score}分)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { viewModel.removeQuestion(index) }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除")
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddExamQuestionDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { content, type, options, answer, score ->
                viewModel.addQuestion(content, type, options, answer, score)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddExamQuestionDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, Int) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("math") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var score by remember { mutableStateOf("10") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加题目") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row {
                    listOf("math" to "数学", "chinese" to "语文", "english" to "英语").forEach { (k, l) ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 8.dp)) {
                            RadioButton(selected = type == k, onClick = { type = k })
                            Text(l, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("题目") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("A") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("B") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("C") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("D") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("答案") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = score, onValueChange = { score = it }, label = { Text("分值") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val opts = "[\"$optA\",\"$optB\",\"$optC\",\"$optD\"]"
                    onAdd(content, type, opts, answer, score.toIntOrNull() ?: 10)
                },
                enabled = content.isNotBlank() && answer.isNotBlank()
            ) { Text("添加") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
