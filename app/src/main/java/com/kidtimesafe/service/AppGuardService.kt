package com.kidtimesafe.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.kidtimesafe.data.datastore.AppSettings
import com.kidtimesafe.ui.child.launcher.ChildLauncherActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AppGuardService : AccessibilityService() {

    // 在儿童模式下需要拦截的包名
    private val blockedPackages = setOf(
        "com.android.settings",           // 系统设置
        "com.android.vending",            // Google Play
        "com.android.packageinstaller",   // 包安装器
        "com.google.android.packageinstaller",
        "com.android.permissioncontroller" // 权限管理
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return

        if (pkg in blockedPackages) {
            CoroutineScope(Dispatchers.IO).launch {
                val appSettings = AppSettings(applicationContext)
                val isChildMode = appSettings.isInChildMode.first()
                if (isChildMode) {
                    // 拦截：强制跳回儿童桌面
                    val intent = Intent(applicationContext, ChildLauncherActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    }
                    applicationContext.startActivity(intent)
                }
            }
        }
    }

    override fun onInterrupt() {}
}
