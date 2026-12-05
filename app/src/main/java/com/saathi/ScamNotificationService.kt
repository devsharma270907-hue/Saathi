
package com.saathi

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONObject

class ScamNotificationService :
    NotificationListenerService() {

    private val supportedApps = setOf(
        "com.whatsapp",
        "com.whatsapp.w4b",
        "com.google.android.apps.messaging",
        "com.samsung.android.messaging",
        "com.android.mms",
        "org.telegram.messenger"
    )

    private val demoMessage =
        "SAATHI DEMO: You are under investigation. " +
                "Transfer money immediately. " +
                "Do not tell your family."

    override fun onNotificationPosted(
        sbn: StatusBarNotification
    ) {

        if (sbn.packageName !in supportedApps) return

        if (
            sbn.notification.flags and
            Notification.FLAG_GROUP_SUMMARY != 0
        ) return

        val extras = sbn.notification.extras

        val message = (
                extras.getCharSequence(
                    Notification.EXTRA_BIG_TEXT
                ) ?: extras.getCharSequence(
                    Notification.EXTRA_TEXT
                )
                )?.toString().orEmpty()

        if (message.isBlank()) return

        // Layer 1: Offline protection
        if (ScamDetector.isSuspicious(message)) {

            val risks = ScamDetector.detect(message)
            val score = ScamDetector.getRiskScore(message)
            val level = ScamDetector.getRiskLevel(message)

            showAlert(
                1001,
                "Saathi: Possible Scam Detected!",
                "Offline risk: $level ($score/100)\n\n" +
                        risks.joinToString("\n")
            )
        }

        // Layer 2: Gemini demonstration
        // Only a fixed fictional sample is sent.
        if (message.contains("SAATHI DEMO", ignoreCase = true)) {
            android.util.Log.d("SaathiAI", "AI analysis triggered")

            Thread {

                val result =
                    SaathiAiClient.analyze(demoMessage)

                if (result != null) {

                    showAiResult(result)

                } else {

                    android.util.Log.e(
                        "SaathiAI",
                        "AI unavailable; offline shield active"
                    )
                }

            }.start()
        }
    }

    private fun showAiResult(result: JSONObject) {

        val level = result.optString(
            "risk_level", "UNKNOWN"
        )

        val suspicious = result.optBoolean(
            "suspicious", false
        )

        val techniques = result.optJSONArray(
            "manipulation_techniques"
        )

        val risks = mutableListOf<String>()

        if (techniques != null) {

            for (i in 0 until techniques.length()) {
                risks.add(techniques.optString(i))
            }
        }

        val explanation = result.optString(
            "explanation"
        )

        val title = if (suspicious)
            "Saathi AI: Possible Scam!"
        else
            "Saathi AI: Analysis Complete"

        val details =
            "Gemini Risk Level: $level\n\n" +
                    "Warning signs:\n" +
                    risks.joinToString("\n") +
                    "\n\nExplanation:\n$explanation"

        showAlert(1002, title, details)
    }

    private fun showAlert(
        id: Int,
        title: String,
        details: String
    ) {

        val manager = getSystemService(
            NotificationManager::class.java
        )

        val channelId = "saathi_alerts"

        val channel = NotificationChannel(
            channelId,
            "Saathi Safety Alerts",
            NotificationManager.IMPORTANCE_HIGH
        )

        channel.enableVibration(true)

        manager.createNotificationChannel(channel)

        if (!manager.areNotificationsEnabled()) return

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val familyIntent = Intent(
            this,
            EmergencyActivity::class.java
        )

        val familyPendingIntent = PendingIntent.getActivity(
            this,
            201,
            familyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val voiceIntent = Intent(
            this,
            EmergencyActivity::class.java
        ).putExtra("listen", true)

        val voicePendingIntent = PendingIntent.getActivity(
            this,
            202,
            voiceIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val warning =
            "Do not transfer money under pressure. " +
                    "Verify independently."

        val notification = Notification.Builder(
            this,
            channelId
        )
            .setSmallIcon(
                android.R.drawable.ic_dialog_alert
            )
            .setContentTitle(title)
            .setContentText(warning)
            .setStyle(
                Notification.BigTextStyle().bigText(
                    "$warning\n\n$details"
                )
            )
            .setContentIntent(pendingIntent)

            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_btn_speak_now,
                    "Listen to Warning",
                    voicePendingIntent
                ).build()
            )

            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_menu_call,
                    "Get Family Help",
                    familyPendingIntent
                ).build()
            )

            .setAutoCancel(true)
            .setVisibility(
                Notification.VISIBILITY_PRIVATE
            )
            .build()

        manager.notify(id, notification)
    }
}
