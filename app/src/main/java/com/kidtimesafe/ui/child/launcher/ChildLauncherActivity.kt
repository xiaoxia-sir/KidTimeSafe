package com.kidtimesafe.ui.child.launcher

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.provider.Settings
import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.lifecycleScope
import com.kidtimesafe.data.datastore.AppSettings
import com.kidtimesafe.data.db.dao.RecordDao
import com.kidtimesafe.data.db.entity.QuizRecord
import com.kidtimesafe.data.db.entity.WrongQuestion
import com.kidtimesafe.ui.child.quiz.ChildQuizScreen
import com.kidtimesafe.ui.child.quiz.GeneratedQuestion
import com.kidtimesafe.ui.child.quiz.QuizGenerator
import com.kidtimesafe.ui.child.quiz.WrongAnswerInfo
import com.kidtimesafe.service.ChildModeService
import com.kidtimesafe.ui.theme.KidTimeSafeTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChildAppItem(
    val packageName: String,
    val appName: String,
    val icon: Drawable?
)

// 儿童空间状态
enum class ChildScreenState {
    LOADING, QUIZ, DESKTOP, TIME_UP
}

@AndroidEntryPoint
class ChildLauncherActivity : ComponentActivity() {

    @Inject
    lateinit var appSettings: AppSettings

    @Inject
    lateinit var recordDao: RecordDao

    // 同步标记，用于 onPause 中快速判断是否在儿童模式
    @Volatile
    var isChildModeActive = true
        internal set

    // 正在启动白名单应用时为 true，临时放行 onPause 拦截
    @Volatile
    var isLaunchingApp = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            val isChildMode = appSettings.isInChildMode.first()
            if (!isChildMode) {
                isChildModeActive = false
                ChildModeService.stop(this@ChildLauncherActivity)
                // 直接启动系统桌面，而不是跳转 MainActivity，避免死循环
                launchSystemLauncher(this@ChildLauncherActivity)
                return@launch
            }
            isChildModeActive = true
            // 启动前台服务保活
            ChildModeService.start(this@ChildLauncherActivity)
        }

        setContent {
            KidTimeSafeTheme(isChildMode = true) {
                ChildModeHost(
                    activity = this@ChildLauncherActivity,
                    appSettings = appSettings,
                    recordDao = recordDao
                )
            }
        }

        enterImmersiveMode()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enterImmersiveMode()
        } else if (isChildModeActive) {
            // 状态栏被拉下或导航栏出现，立即收回
            collapseStatusBar()
        }
    }

    private fun enterImmersiveMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
        }
    }

    /**
     * 通过反射调用系统服务收回状态栏/通知栏
     */
    @SuppressLint("WrongConstant")
    private fun collapseStatusBar() {
        try {
            val service = getSystemService("statusbar")
            val clazz = Class.forName("android.app.StatusBarManager")
            val method = clazz.getMethod("collapsePanels")
            method.invoke(service)
        } catch (_: Exception) {}
        // 收回后重新进入沉浸模式
        enterImmersiveMode()
    }

    override fun onResume() {
        super.onResume()
        isLaunchingApp = false
        enterImmersiveMode()
    }

    override fun onPause() {
        super.onPause()
        // 正在启动白名单应用时不拦截
        if (isChildModeActive && !isLaunchingApp) {
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            am.moveTaskToFront(taskId, 0)
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // 用户主动按 Home 时触发；启动白名单应用时放行
        if (isChildModeActive && !isLaunchingApp) {
            val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            am.moveTaskToFront(taskId, 0)
        }
    }

    override fun onStop() {
        super.onStop()
        // 兆底拉回，白名单应用放行
        if (isChildModeActive && !isLaunchingApp) {
            window.decorView.postDelayed({
                if (isChildModeActive && !isLaunchingApp) {
                    val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                    am.moveTaskToFront(taskId, 0)
                }
            }, 200)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // 拦截返回键
    }

    companion object {
        /**
         * 启动系统原始桌面（排除本应用）
         * 找到其他 HOME launcher 直接启动，避免回到本应用形成死循环
         */
        fun launchSystemLauncher(activity: ComponentActivity) {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
            }
            val launchers = activity.packageManager.queryIntentActivities(homeIntent, 0)
                .filter { it.activityInfo.packageName != activity.packageName }

            if (launchers.isNotEmpty()) {
                // 直接启动找到的第一个系统桌面
                val target = launchers[0].activityInfo
                val intent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    component = ComponentName(target.packageName, target.name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activity.startActivity(intent)
            } else {
                // 找不到其他桌面，打开系统桌面设置
                activity.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
            }
            activity.finishAffinity()
        }
    }
}

/**
 * 儿童模式主入口：加载 → 答题 → 桌面
 */
@Composable
fun ChildModeHost(
    activity: ChildLauncherActivity,
    appSettings: AppSettings,
    recordDao: RecordDao
) {
    var screenState by remember { mutableStateOf(ChildScreenState.LOADING) }
    var questions by remember { mutableStateOf<List<GeneratedQuestion>>(emptyList()) }
    var remainingSeconds by remember { mutableLongStateOf(0L) }
    var rewardMinutes by remember { mutableIntStateOf(0) }
    var quizStartTime by remember { mutableLongStateOf(0L) }

    // 加载配置并决定状态
    LaunchedEffect(Unit) {
        val remaining = appSettings.remainingSeconds.first()
        if (remaining > 0) {
            remainingSeconds = remaining
            screenState = ChildScreenState.DESKTOP
        } else {
            // 生成题目
            val ageGroup = appSettings.ageGroup.first()
            val difficulty = appSettings.difficulty.first()
            val count = appSettings.questionCount.first()
            rewardMinutes = appSettings.quizFixedMinutes.first()
            questions = QuizGenerator.generate(ageGroup, difficulty, count)
            quizStartTime = System.currentTimeMillis()
            screenState = ChildScreenState.QUIZ
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        when (screenState) {
            ChildScreenState.LOADING -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            ChildScreenState.QUIZ -> {
                ChildQuizScreen(
                    questions = questions,
                    onQuizFinished = { correct, total, wrongAnswers ->
                        // 全部答对才奖励时间，否则按比例
                        val earnedMinutes = (rewardMinutes * correct.toFloat() / total).toInt()
                        val earnedSeconds = earnedMinutes * 60L
                        val durationSecs = ((System.currentTimeMillis() - quizStartTime) / 1000).toInt()
                        activity.lifecycleScope.launch {
                            appSettings.setRemainingSeconds(earnedSeconds)
                            // 保存答题记录
                            recordDao.insertQuizRecord(
                                QuizRecord(
                                    mode = "quiz",
                                    totalQuestions = total,
                                    correctCount = correct,
                                    rewardMinutes = earnedMinutes,
                                    durationSeconds = durationSecs
                                )
                            )
                            // 保存错题
                            wrongAnswers.forEach { wrong ->
                                recordDao.insertWrongQuestion(
                                    WrongQuestion(
                                        questionContent = wrong.questionContent,
                                        questionOptions = wrong.options.joinToString(","),
                                        correctAnswer = wrong.correctAnswer,
                                        childAnswer = wrong.childAnswer,
                                        questionType = "math",
                                        sourceType = "quiz"
                                    )
                                )
                            }
                        }
                        remainingSeconds = earnedSeconds
                        screenState = ChildScreenState.DESKTOP
                    }
                )
            }
            ChildScreenState.DESKTOP -> {
                ChildDesktopScreen(
                    activity = activity,
                    appSettings = appSettings,
                    remainingSeconds = remainingSeconds,
                    onTimeUp = {
                        screenState = ChildScreenState.TIME_UP
                    },
                    onSecondsUpdate = { secs ->
                        remainingSeconds = secs
                    }
                )
            }
            ChildScreenState.TIME_UP -> {
                TimeUpScreen(
                    activity = activity,
                    appSettings = appSettings,
                    onStartQuiz = {
                        // 重新生成题目
                        activity.lifecycleScope.launch {
                            val ageGroup = appSettings.ageGroup.first()
                            val difficulty = appSettings.difficulty.first()
                            val count = appSettings.questionCount.first()
                            rewardMinutes = appSettings.quizFixedMinutes.first()
                            questions = QuizGenerator.generate(ageGroup, difficulty, count)
                            quizStartTime = System.currentTimeMillis()
                            screenState = ChildScreenState.QUIZ
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildDesktopScreen(
    activity: ChildLauncherActivity,
    appSettings: AppSettings,
    remainingSeconds: Long,
    onTimeUp: () -> Unit,
    onSecondsUpdate: (Long) -> Unit
) {
    val pm = activity.packageManager
    var apps by remember { mutableStateOf<List<ChildAppItem>>(emptyList()) }
    var showExitDialog by remember { mutableStateOf(false) }
    var exitPin by remember { mutableStateOf("") }
    var exitError by remember { mutableStateOf(false) }
    var currentSeconds by remember { mutableLongStateOf(remainingSeconds) }

    // 倒计时
    LaunchedEffect(Unit) {
        while (currentSeconds > 0) {
            delay(1000L)
            currentSeconds--
            onSecondsUpdate(currentSeconds)
            // 每30秒保存一次
            if (currentSeconds % 30 == 0L) {
                appSettings.setRemainingSeconds(currentSeconds)
            }
        }
        appSettings.setRemainingSeconds(0L)
        onTimeUp()
    }

    val minutes = currentSeconds / 60
    val seconds = currentSeconds % 60
    val timeText = String.format("%02d:%02d", minutes, seconds)

    // 加载白名单应用
    LaunchedEffect(Unit) {
        val whitelist = appSettings.whitelistPackages.first()
        apps = whitelist.mapNotNull { pkg ->
            try {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                ChildAppItem(
                    packageName = pkg,
                    appName = appInfo.loadLabel(pm).toString(),
                    icon = pm.getApplicationIcon(pkg)
                )
            } catch (e: PackageManager.NameNotFoundException) {
                null
            }
        }.sortedBy { it.appName }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            timeText,
                            color = if (currentSeconds < 300) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = { showExitDialog = true }) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "退出儿童空间",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (apps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("暂无可用应用", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("请家长在白名单中添加允许使用的应用", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(apps, key = { it.packageName }) { app ->
                    AppGridItem(
                        app = app,
                        onClick = {
                            val intent = pm.getLaunchIntentForPackage(app.packageName)
                            if (intent != null) {
                                activity.isLaunchingApp = true
                                activity.startActivity(intent)
                            }
                        }
                    )
                }
            }
        }
    }

    // 退出验证对话框
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false; exitPin = ""; exitError = false },
            title = { Text("退出儿童空间") },
            text = {
                Column {
                    Text("请输入家长密码以退出")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = exitPin,
                        onValueChange = { exitPin = it; exitError = false },
                        label = { Text("密码") },
                        singleLine = true,
                        isError = exitError,
                        supportingText = if (exitError) {{ Text("密码错误") }} else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    activity.lifecycleScope.launch {
                        val hash = appSettings.parentPinHash.first()
                        val salt = appSettings.parentPinSalt.first()
                        if (hash.isNotEmpty() && salt.isNotEmpty()) {
                            val inputHash = com.kidtimesafe.util.CryptoUtil.hashPin(exitPin, salt)
                            if (inputHash == hash) {
                                activity.isChildModeActive = false
                                appSettings.setInChildMode(false)
                                appSettings.setRemainingSeconds(currentSeconds)
                                ChildModeService.stop(activity)
                                ChildLauncherActivity.launchSystemLauncher(activity)
                            } else {
                                exitError = true
                            }
                        } else {
                            activity.isChildModeActive = false
                            appSettings.setInChildMode(false)
                            appSettings.setRemainingSeconds(currentSeconds)
                            ChildModeService.stop(activity)
                            ChildLauncherActivity.launchSystemLauncher(activity)
                        }
                    }
                }) { Text("确认") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false; exitPin = ""; exitError = false }) { Text("取消") }
            }
        )
    }
}

@Composable
fun TimeUpScreen(
    activity: ChildLauncherActivity,
    appSettings: AppSettings,
    onStartQuiz: () -> Unit
) {
    var showExitDialog by remember { mutableStateOf(false) }
    var exitPin by remember { mutableStateOf("") }
    var exitError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Timer,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.error
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "您的使用时间已用完",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "请继续答题获取更多时间，或请家长帮助退出",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onStartQuiz,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("继续答题", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { showExitDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("退出儿童空间", style = MaterialTheme.typography.titleMedium)
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false; exitPin = ""; exitError = false },
            title = { Text("退出儿童空间") },
            text = {
                Column {
                    Text("请输入家长密码以退出")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = exitPin,
                        onValueChange = { exitPin = it; exitError = false },
                        label = { Text("密码") },
                        singleLine = true,
                        isError = exitError,
                        supportingText = if (exitError) {{ Text("密码错误") }} else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    activity.lifecycleScope.launch {
                        val hash = appSettings.parentPinHash.first()
                        val salt = appSettings.parentPinSalt.first()
                        if (hash.isNotEmpty() && salt.isNotEmpty()) {
                            val inputHash = com.kidtimesafe.util.CryptoUtil.hashPin(exitPin, salt)
                            if (inputHash == hash) {
                                activity.isChildModeActive = false
                                appSettings.setInChildMode(false)
                                appSettings.setRemainingSeconds(0L)
                                ChildModeService.stop(activity)
                                ChildLauncherActivity.launchSystemLauncher(activity)
                            } else {
                                exitError = true
                            }
                        } else {
                            activity.isChildModeActive = false
                            appSettings.setInChildMode(false)
                            appSettings.setRemainingSeconds(0L)
                            ChildModeService.stop(activity)
                            ChildLauncherActivity.launchSystemLauncher(activity)
                        }
                    }
                }) { Text("确认") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false; exitPin = ""; exitError = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun AppGridItem(app: ChildAppItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        app.icon?.let {
            Image(
                bitmap = it.toBitmap(64, 64).asImageBitmap(),
                contentDescription = app.appName,
                modifier = Modifier.size(48.dp)
            )
        } ?: Box(modifier = Modifier.size(48.dp))

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = app.appName,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
