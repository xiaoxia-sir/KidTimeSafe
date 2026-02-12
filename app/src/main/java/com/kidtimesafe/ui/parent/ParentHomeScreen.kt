package com.kidtimesafe.ui.parent

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.kidtimesafe.data.datastore.AppSettings
import com.kidtimesafe.service.ChildModeService
import com.kidtimesafe.ui.child.launcher.ChildLauncherActivity
import com.kidtimesafe.ui.navigation.Screen
import android.widget.Toast
import androidx.activity.ComponentActivity
import kotlinx.coroutines.launch

data class HomeMenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentHomeScreen(
    navController: NavController,
    appSettings: AppSettings
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInChildMode by appSettings.isInChildMode.collectAsState(initial = false)

    // 设置默认桌面后启动儿童空间
    val launcherResult = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (isDefaultLauncher(context)) {
            // 设置成功，启动儿童空间
            context.startActivity(
                Intent(context, ChildLauncherActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } else {
            // 用户取消了，恢复标记并提示
            scope.launch { appSettings.setInChildMode(false) }
            Toast.makeText(context, "请将 KidTimeSafe 设为默认桌面才能启动儿童空间", Toast.LENGTH_LONG).show()
        }
    }

    val menuItems = listOf(
        HomeMenuItem("白名单管理", "选择儿童可使用的APP", Icons.Default.Apps, Screen.WhitelistManage.route),
        HomeMenuItem("答题设置", "配置答题模式和规则", Icons.Default.Quiz, Screen.QuizSetting.route),
        HomeMenuItem("试卷管理", "创建、导入和管理试卷", Icons.Default.Description, Screen.ExamManage.route),
        HomeMenuItem("题库管理", "添加和编辑题目", Icons.Default.LibraryBooks, Screen.QuestionManage.route),
        HomeMenuItem("分数规则", "设置分数与时长对应关系", Icons.Default.Rule, Screen.ScoreRuleSetting.route),
        HomeMenuItem("时长设置", "设置使用时长限制", Icons.Default.Timer, Screen.TimeSetting.route),
        HomeMenuItem("使用记录", "查看答题和使用统计", Icons.Default.BarChart, Screen.Records.route),
        HomeMenuItem("错题本", "查看孩子的错题记录", Icons.Default.EditNote, Screen.WrongQuestions.route),
        HomeMenuItem("紧急联系人", "设置紧急呼叫号码", Icons.Default.Phone, Screen.EmergencyContact.route),
        HomeMenuItem("修改密码", "修改家长管理密码", Icons.Default.Lock, Screen.ChangePassword.route),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("KidTimeSafe") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            if (isInChildMode) {
                // 当前在儿童模式，显示退出按钮
                ExtendedFloatingActionButton(
                    onClick = {
                        scope.launch {
                            appSettings.setInChildMode(false)
                            appSettings.setRemainingSeconds(0L)
                        }
                        ChildModeService.stop(context)
                        // 直接启动系统桌面并关闭应用
                        (context as? ComponentActivity)?.let {
                            ChildLauncherActivity.launchSystemLauncher(it)
                        }
                    },
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = null) },
                    text = { Text("退出儿童空间") },
                    containerColor = MaterialTheme.colorScheme.error
                )
            } else {
                ExtendedFloatingActionButton(
                    onClick = {
                        // 先设置标记，这样 RoleManager 确认后系统打开 ChildLauncherActivity 时已经是儿童模式
                        scope.launch { appSettings.setInChildMode(true) }
                        if (!isDefaultLauncher(context)) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                val roleManager = context.getSystemService(Context.ROLE_SERVICE) as android.app.role.RoleManager
                                launcherResult.launch(
                                    roleManager.createRequestRoleIntent(android.app.role.RoleManager.ROLE_HOME)
                                )
                            } else {
                                launcherResult.launch(Intent(Settings.ACTION_HOME_SETTINGS))
                            }
                        } else {
                            context.startActivity(
                                Intent(context, ChildLauncherActivity::class.java)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    },
                    icon = { Icon(Icons.Default.ChildCare, contentDescription = null) },
                    text = { Text("启动儿童空间") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // 功能卡片网格
            menuItems.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { item ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 6.dp)
                                .clickable {
                                    navController.navigate(item.route)
                                },
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    // 如果行中只有一个元素，用 Spacer 填充
                    if (row.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private fun isDefaultLauncher(context: Context): Boolean {
    val intent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_HOME)
    }
    val resolveInfo = context.packageManager.resolveActivity(intent, 0)
    return resolveInfo?.activityInfo?.packageName == context.packageName
}
