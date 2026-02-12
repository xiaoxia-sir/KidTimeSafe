package com.kidtimesafe.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.kidtimesafe.data.datastore.AppSettings
import com.kidtimesafe.ui.child.launcher.ChildLauncherActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val appSettings = AppSettings(context)
            CoroutineScope(Dispatchers.IO).launch {
                val isChildMode = appSettings.isInChildMode.first()
                if (isChildMode) {
                    // 启动前台服务保活
                    ChildModeService.start(context)
                    // 启动儿童桌面
                    val launchIntent = Intent(context, ChildLauncherActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(launchIntent)
                }
            }
        }
    }
}
