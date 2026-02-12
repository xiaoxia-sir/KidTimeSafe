package com.kidtimesafe.ui.setup

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kidtimesafe.service.AdminReceiver

data class SetupStep(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val isGranted: () -> Boolean,
    val requestPermission: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    onSetupComplete: () -> Unit,
    viewModel: SetupViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var currentStep by remember { mutableIntStateOf(0) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        refreshTrigger++
    }

    val steps = remember(refreshTrigger) {
        listOf(
            SetupStep(
                title = "开启辅助功能",
                description = "用于拦截孩子打开系统设置等操作",
                icon = Icons.Default.Accessibility,
                isGranted = { isAccessibilityEnabled(context) },
                requestPermission = {
                    launcher.launch(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
            ),
            SetupStep(
                title = "激活设备管理员",
                description = "防止应用被卸载",
                icon = Icons.Default.AdminPanelSettings,
                isGranted = { isDeviceAdminActive(context) },
                requestPermission = {
                    val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                        putExtra(
                            DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                            ComponentName(context, AdminReceiver::class.java)
                        )
                        putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "防止孩子卸载应用")
                    }
                    launcher.launch(intent)
                }
            ),
            SetupStep(
                title = "悬浮窗权限",
                description = "用于显示锁定界面",
                icon = Icons.Default.Layers,
                isGranted = { Settings.canDrawOverlays(context) },
                requestPermission = {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        android.net.Uri.parse("package:${context.packageName}")
                    )
                    launcher.launch(intent)
                }
            ),
            SetupStep(
                title = "使用情况访问",
                description = "用于统计应用使用时长",
                icon = Icons.Default.QueryStats,
                isGranted = { isUsageStatsGranted(context) },
                requestPermission = {
                    launcher.launch(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                }
            )
        )
    }

    // 自动推进到下一个未完成的步骤
    LaunchedEffect(refreshTrigger) {
        val nextIncomplete = steps.indexOfFirst { !it.isGranted() }
        if (nextIncomplete == -1) {
            viewModel.completeSetup()
            onSetupComplete()
        } else {
            currentStep = nextIncomplete
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("初始设置") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "需要开启以下权限才能正常使用",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 进度指示
            LinearProgressIndicator(
                progress = { steps.count { it.isGranted() }.toFloat() / steps.size },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${steps.count { it.isGranted() }}/${steps.size} 已完成",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 步骤列表
            steps.forEachIndexed { index, step ->
                val granted = step.isGranted()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (granted)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        else
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (granted) Icons.Default.CheckCircle else step.icon,
                            contentDescription = null,
                            tint = if (granted)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = step.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!granted) {
                            Button(onClick = step.requestPermission) {
                                Text("开启")
                            }
                        }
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

private fun isAccessibilityEnabled(context: Context): Boolean {
    val service = "${context.packageName}/${context.packageName}.service.AppGuardService"
    val enabledServices = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
    return enabledServices.contains(service)
}

private fun isDeviceAdminActive(context: Context): Boolean {
    val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    return dpm.isAdminActive(ComponentName(context, AdminReceiver::class.java))
}

private fun isUsageStatsGranted(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
    val mode = appOps.unsafeCheckOpNoThrow(
        android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
        android.os.Process.myUid(),
        context.packageName
    )
    return mode == android.app.AppOpsManager.MODE_ALLOWED
}
