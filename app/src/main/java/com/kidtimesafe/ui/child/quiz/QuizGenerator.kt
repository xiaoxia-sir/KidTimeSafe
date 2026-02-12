package com.kidtimesafe.ui.child.quiz

import kotlin.random.Random

data class GeneratedQuestion(
    val content: String,
    val options: List<String>,
    val correctAnswer: String
)

object QuizGenerator {

    fun generate(ageGroup: String, difficulty: String, count: Int): List<GeneratedQuestion> {
        return (1..count).map { generateOne(ageGroup, difficulty) }
    }

    private fun generateOne(ageGroup: String, difficulty: String): GeneratedQuestion {
        return when (ageGroup) {
            "3-6" -> generateSimple(difficulty)
            "7-9" -> generateMedium(difficulty)
            "10-12" -> generateAdvanced(difficulty)
            else -> generateMedium(difficulty)
        }
    }

    // 3-6岁：10以内加减
    private fun generateSimple(difficulty: String): GeneratedQuestion {
        val max = if (difficulty == "basic") 10 else 20
        val isAdd = Random.nextBoolean()
        val a: Int
        val b: Int
        val answer: Int
        val op: String

        if (isAdd) {
            a = Random.nextInt(1, max)
            b = Random.nextInt(1, max - a + 1)
            answer = a + b
            op = "+"
        } else {
            a = Random.nextInt(2, max + 1)
            b = Random.nextInt(1, a)
            answer = a - b
            op = "-"
        }

        return buildQuestion("$a $op $b = ?", answer)
    }

    // 7-9岁：两位数加减、简单乘法
    private fun generateMedium(difficulty: String): GeneratedQuestion {
        val type = Random.nextInt(3) // 0=加 1=减 2=乘
        return when (type) {
            0 -> {
                val max = if (difficulty == "basic") 50 else 100
                val a = Random.nextInt(10, max)
                val b = Random.nextInt(1, max - a + 1)
                buildQuestion("$a + $b = ?", a + b)
            }
            1 -> {
                val max = if (difficulty == "basic") 50 else 100
                val a = Random.nextInt(10, max + 1)
                val b = Random.nextInt(1, a)
                buildQuestion("$a - $b = ?", a - b)
            }
            else -> {
                val max = if (difficulty == "basic") 9 else 12
                val a = Random.nextInt(2, max + 1)
                val b = Random.nextInt(2, max + 1)
                buildQuestion("$a × $b = ?", a * b)
            }
        }
    }

    // 10-12岁：大数加减、乘除、混合
    private fun generateAdvanced(difficulty: String): GeneratedQuestion {
        val type = Random.nextInt(4)
        return when (type) {
            0 -> {
                val a = Random.nextInt(100, 999)
                val b = Random.nextInt(10, 500)
                buildQuestion("$a + $b = ?", a + b)
            }
            1 -> {
                val a = Random.nextInt(100, 999)
                val b = Random.nextInt(10, a)
                buildQuestion("$a - $b = ?", a - b)
            }
            2 -> {
                val max = if (difficulty == "basic") 12 else 20
                val a = Random.nextInt(2, max + 1)
                val b = Random.nextInt(2, max + 1)
                buildQuestion("$a × $b = ?", a * b)
            }
            else -> {
                val b = Random.nextInt(2, 13)
                val answer = Random.nextInt(2, if (difficulty == "basic") 13 else 25)
                val a = b * answer
                buildQuestion("$a ÷ $b = ?", answer)
            }
        }
    }

    private fun buildQuestion(content: String, correctAnswer: Int): GeneratedQuestion {
        val correct = correctAnswer.toString()
        // 生成3个干扰项
        val wrongSet = mutableSetOf<String>()
        while (wrongSet.size < 3) {
            val offset = Random.nextInt(1, maxOf(correctAnswer / 2, 5) + 1) * if (Random.nextBoolean()) 1 else -1
            val wrong = correctAnswer + offset
            if (wrong >= 0 && wrong.toString() != correct) {
                wrongSet.add(wrong.toString())
            }
        }
        val options = (wrongSet.toList() + correct).shuffled()
        return GeneratedQuestion(content = content, options = options, correctAnswer = correct)
    }
}
