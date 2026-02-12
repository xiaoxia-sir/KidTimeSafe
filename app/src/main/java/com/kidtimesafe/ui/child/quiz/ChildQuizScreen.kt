package com.kidtimesafe.ui.child.quiz

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class WrongAnswerInfo(
    val questionContent: String,
    val options: List<String>,
    val correctAnswer: String,
    val childAnswer: String
)

/**
 * 儿童答题界面
 * @param questions 题目列表
 * @param onQuizFinished 答题结束，回调 (正确数, 总数, 错题列表)
 */
@Composable
fun ChildQuizScreen(
    questions: List<GeneratedQuestion>,
    onQuizFinished: (correctCount: Int, totalCount: Int, wrongAnswers: List<WrongAnswerInfo>) -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var showResult by remember { mutableStateOf(false) }
    val wrongAnswers = remember { mutableListOf<WrongAnswerInfo>() }

    if (currentIndex >= questions.size) {
        // 答题结束 — 显示结果
        QuizResultScreen(
            correct = correctCount,
            total = questions.size,
            onContinue = { onQuizFinished(correctCount, questions.size, wrongAnswers.toList()) }
        )
        return
    }

    val question = questions[currentIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 进度
        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / questions.size },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "第 ${currentIndex + 1} / ${questions.size} 题",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(40.dp))

        // 题目
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = question.content,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 选项 2x2 网格
        val rows = question.options.chunked(2)
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { option ->
                    val isSelected = selectedAnswer == option
                    val isCorrect = option == question.correctAnswer
                    val color = when {
                        !showResult -> {
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        }
                        isCorrect -> MaterialTheme.colorScheme.tertiary
                        isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    Button(
                        onClick = {
                            if (!showResult) {
                                selectedAnswer = option
                                showResult = true
                                if (option == question.correctAnswer) {
                                    correctCount++
                                } else {
                                    wrongAnswers.add(
                                        WrongAnswerInfo(
                                            questionContent = question.content,
                                            options = question.options,
                                            correctAnswer = question.correctAnswer,
                                            childAnswer = option
                                        )
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = color)
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.weight(1f))

        // 下一题按钮
        if (showResult) {
            Button(
                onClick = {
                    currentIndex++
                    selectedAnswer = null
                    showResult = false
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (currentIndex + 1 >= questions.size) "查看结果" else "下一题",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun QuizResultScreen(
    correct: Int,
    total: Int,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (correct == total) "全部答对！太棒了！" else "答题完成！",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$correct / $total",
                    style = MaterialTheme.typography.displayLarge
                )
                Text(
                    text = "正确",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("开始玩耍", style = MaterialTheme.typography.titleMedium)
        }
    }
}
