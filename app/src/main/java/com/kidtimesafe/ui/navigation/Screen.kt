package com.kidtimesafe.ui.navigation

sealed class Screen(val route: String) {
    // 初始化
    data object Setup : Screen("setup")
    data object SetPassword : Screen("set_password")
    data object VerifyPassword : Screen("verify_password")

    // 家长端
    data object ParentHome : Screen("parent_home")
    data object WhitelistManage : Screen("whitelist_manage")
    data object QuizSetting : Screen("quiz_setting")
    data object ExamManage : Screen("exam_manage")
    data object ExamEdit : Screen("exam_edit/{examId}") {
        fun createRoute(examId: Long) = "exam_edit/$examId"
    }
    data object QuestionManage : Screen("question_manage")
    data object ScoreRuleSetting : Screen("score_rule_setting")
    data object TimeSetting : Screen("time_setting")
    data object Records : Screen("records")
    data object WrongQuestions : Screen("wrong_questions")
    data object ChangePassword : Screen("change_password")
    data object EmergencyContact : Screen("emergency_contact")

    // 儿童端
    data object ChildQuiz : Screen("child_quiz")
    data object ChildExam : Screen("child_exam")
    data object ChildScore : Screen("child_score/{score}/{totalScore}") {
        fun createRoute(score: Int, totalScore: Int) = "child_score/$score/$totalScore"
    }
    data object ChildLock : Screen("child_lock")
}
