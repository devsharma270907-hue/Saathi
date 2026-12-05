
package com.saathi

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.content.Intent
import android.content.ComponentName
import android.app.NotificationManager
import android.provider.Settings

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

class MainActivity : ComponentActivity() {

    private var guardianEnabled by mutableStateOf(false)
    private var alertsEnabled by mutableStateOf(false)

    override fun onResume() {
        super.onResume()

        val manager = getSystemService(
            NotificationManager::class.java
        )

        guardianEnabled =
            manager.isNotificationListenerAccessGranted(
                ComponentName(
                    this,
                    ScamNotificationService::class.java
                )
            )

        alertsEnabled = manager.areNotificationsEnabled()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF101827)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .padding(24.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.Center
                    ) {

                        Text(
                            text = "SAATHI",
                            color = Color.White,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Your Digital Safety Companion",
                            color = Color.LightGray,
                            fontSize = 16.sp
                        )

                        Spacer(Modifier.height(30.dp))

                        Text(
                            text = if (guardianEnabled)
                                "Guardian Access Enabled"
                            else
                                "Guardian Access Disabled",

                            color = if (guardianEnabled)
                                Color(0xFF34D399)
                            else
                                Color(0xFFF87171),

                            fontSize = 20.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = if (alertsEnabled)
                                "Safety Alerts Enabled"
                            else
                                "Safety Alerts Disabled",

                            color = if (alertsEnabled)
                                Color(0xFF34D399)
                            else
                                Color(0xFFF87171),

                            fontSize = 20.sp
                        )

                        Spacer(Modifier.height(30.dp))

                        Button(
                            onClick = {
                                startActivity(
                                    Intent(
                                        Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                        ) {
                            Text("Enable Guardian Access")
                        }

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= 33) {
                                    requestPermissions(
                                        arrayOf(
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ),
                                        101
                                    )
                                } else {
                                    startActivity(
                                        Intent(
                                            Settings.ACTION_APP_NOTIFICATION_SETTINGS
                                        ).putExtra(
                                            Settings.EXTRA_APP_PACKAGE,
                                            packageName
                                        )
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                        ) {
                            Text("Enable Safety Alerts")
                        }

                        Spacer(Modifier.height(30.dp))

                        Button(
                            onClick = {

                                startActivity(
                                    Intent(
                                        this@MainActivity,
                                        EmergencyActivity::class.java
                                    )
                                )
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                        ) {

                            Text("Family Guardian & Emergency Help")
                        }

                        Spacer(Modifier.height(20.dp))

                        Text(
                            text = "Saathi checks supported message notifications for possible scams.",
                            color = Color.White,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
