package com.kidtimesafe.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.kidtimesafe.data.datastore.AppSettings
import com.kidtimesafe.ui.child.launcher.ChildLauncherActivity
import com.kidtimesafe.ui.navigation.AppNavGraph
import com.kidtimesafe.ui.navigation.Screen
import com.kidtimesafe.ui.theme.KidTimeSafeTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var appSettings: AppSettings

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isSetupComplete by appSettings.isSetupComplete.collectAsState(initial = null)
            val parentPinHash by appSettings.parentPinHash.collectAsState(initial = null)
            val isInChildMode by appSettings.isInChildMode.collectAsState(initial = null)

            // 等待数据加载
            if (isSetupComplete == null || parentPinHash == null || isInChildMode == null) return@setContent

            // 儿童模式：直接跳转 ChildLauncherActivity
            if (isInChildMode == true) {
                LaunchedEffect(Unit) {
                    startActivity(
                        Intent(this@MainActivity, ChildLauncherActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                    finish()
                }
                return@setContent
            }

            val startDestination = when {
                !isSetupComplete!! -> Screen.Setup.route
                parentPinHash!!.isEmpty() -> Screen.SetPassword.route
                else -> Screen.VerifyPassword.route
            }

            KidTimeSafeTheme {
                val navController = rememberNavController()
                AppNavGraph(
                    navController = navController,
                    startDestination = startDestination,
                    appSettings = appSettings
                )
            }
        }
    }
}
