package com.kidtimesafe.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kidtimesafe.data.datastore.AppSettings
import com.kidtimesafe.ui.parent.password.SetPasswordScreen
import com.kidtimesafe.ui.parent.password.VerifyPasswordScreen
import com.kidtimesafe.ui.parent.ParentHomeScreen
import com.kidtimesafe.ui.parent.whitelist.WhitelistScreen
import com.kidtimesafe.ui.parent.quiz.QuizSettingScreen
import com.kidtimesafe.ui.parent.question.QuestionManageScreen
import com.kidtimesafe.ui.parent.exam.ExamManageScreen
import com.kidtimesafe.ui.parent.exam.ExamEditScreen
import com.kidtimesafe.ui.parent.rule.ScoreRuleScreen
import com.kidtimesafe.ui.parent.settings.TimeSettingScreen
import com.kidtimesafe.ui.parent.settings.EmergencyContactScreen
import com.kidtimesafe.ui.parent.records.RecordsScreen
import com.kidtimesafe.ui.parent.records.WrongQuestionsScreen
import com.kidtimesafe.ui.parent.password.ChangePasswordScreen
import com.kidtimesafe.ui.setup.SetupScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String,
    appSettings: AppSettings
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 权限引导
        composable(Screen.Setup.route) {
            SetupScreen(
                onSetupComplete = {
                    navController.navigate(Screen.SetPassword.route) {
                        popUpTo(Screen.Setup.route) { inclusive = true }
                    }
                }
            )
        }

        // 设置密码
        composable(Screen.SetPassword.route) {
            SetPasswordScreen(
                onPasswordSet = {
                    navController.navigate(Screen.ParentHome.route) {
                        popUpTo(Screen.SetPassword.route) { inclusive = true }
                    }
                }
            )
        }

        // 验证密码
        composable(Screen.VerifyPassword.route) {
            VerifyPasswordScreen(
                onVerified = {
                    navController.navigate(Screen.ParentHome.route) {
                        popUpTo(Screen.VerifyPassword.route) { inclusive = true }
                    }
                }
            )
        }

        // 家长端首页
        composable(Screen.ParentHome.route) {
            ParentHomeScreen(navController = navController, appSettings = appSettings)
        }

        // 白名单管理
        composable(Screen.WhitelistManage.route) {
            WhitelistScreen(onBack = { navController.popBackStack() })
        }

        // 答题设置
        composable(Screen.QuizSetting.route) {
            QuizSettingScreen(onBack = { navController.popBackStack() })
        }

        // 题库管理
        composable(Screen.QuestionManage.route) {
            QuestionManageScreen(onBack = { navController.popBackStack() })
        }

        // 试卷管理
        composable(Screen.ExamManage.route) {
            ExamManageScreen(
                onBack = { navController.popBackStack() },
                onEditExam = { examId ->
                    navController.navigate(Screen.ExamEdit.createRoute(examId))
                }
            )
        }

        // 试卷编辑
        composable(
            route = Screen.ExamEdit.route,
            arguments = listOf(navArgument("examId") { type = NavType.LongType })
        ) { backStackEntry ->
            val examId = backStackEntry.arguments?.getLong("examId") ?: 0L
            ExamEditScreen(
                examId = examId,
                onBack = { navController.popBackStack() }
            )
        }

        // 分数规则
        composable(Screen.ScoreRuleSetting.route) {
            ScoreRuleScreen(onBack = { navController.popBackStack() })
        }

        // 时长设置
        composable(Screen.TimeSetting.route) {
            TimeSettingScreen(onBack = { navController.popBackStack() })
        }

        // 紧急联系人
        composable(Screen.EmergencyContact.route) {
            EmergencyContactScreen(onBack = { navController.popBackStack() })
        }

        // 修改密码
        composable(Screen.ChangePassword.route) {
            ChangePasswordScreen(onBack = { navController.popBackStack() })
        }

        // 使用记录
        composable(Screen.Records.route) {
            RecordsScreen(onBack = { navController.popBackStack() })
        }

        // 错题本
        composable(Screen.WrongQuestions.route) {
            WrongQuestionsScreen(onBack = { navController.popBackStack() })
        }
    }
}
