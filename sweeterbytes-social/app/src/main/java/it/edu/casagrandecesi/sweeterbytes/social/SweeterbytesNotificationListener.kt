package it.edu.casagrandecesi.sweeterbytes.social

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.service.notification.NotificationListenerService
import androidx.core.app.NotificationCompat
import android.service.notification.StatusBarNotification
import android.text.SpannableString
import android.util.Log
import androidx.preference.PreferenceManager
import it.edu.casagrandecesi.sweeterbytes.core.Category
import it.edu.casagrandecesi.sweeterbytes.core.KeywordMonitor
import it.edu.casagrandecesi.sweeterbytes.core.MonitorResult
import it.edu.casagrandecesi.sweeterbytes.social.R
import java.util.LinkedList

class SweeterbytesNotificationListener : NotificationListenerService() {

    companion object {
        private const val MAX_NOTIFICATIONS = 100
        private val notificationHistory = LinkedList<NotificationData>()
    }

    fun getRecentNotifications(): List<NotificationData> {
        return notificationHistory.toList()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d("NotificationListener", "Service connected and running in background")
        startForegroundService()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val prefs: SharedPreferences = android.preference.PreferenceManager.getDefaultSharedPreferences(this)
        LocaleHelper.updateLocale(this, prefs.getString("app_language", "en") ?: "en")
        val packageName = sbn.packageName
        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: "No Title"
        val text = extras.get("android.text")?.let {
            when (it) {
                is String -> it
                is SpannableString -> it.toString()
                else -> "" + it
            }
        } ?: "No Text"

        Log.d("NotificationListener", "Notification from: $packageName")
        Log.d("NotificationListener", "Title: $title")
        Log.d("NotificationListener", "Text: $text")

        val notification = NotificationData(packageName, title, text)
        addNotification(notification)
        analyzeNotification(notification)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        Log.d("NotificationListener", "Notification removed from: ${sbn.packageName}")
    }

    private fun addNotification(notification: NotificationData) {
        synchronized(notificationHistory) {
            if (notificationHistory.size >= MAX_NOTIFICATIONS) {
                notificationHistory.removeFirst()
            }
            notificationHistory.add(notification)
        }
    }

    private fun analyzeNotification(notification: NotificationData) {
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        val monitor = KeywordMonitor()

        // Set preferences if needed
        monitor.monitorScam = prefs.getBoolean("monitor_scam", false)
        monitor.monitorCyberbullying = prefs.getBoolean("monitor_cyberbullying", false)
        monitor.monitorHateSpeech = prefs.getBoolean("monitor_hate_speech", false)
        monitor.monitorBestPractices = prefs.getBoolean("monitor_best_practices", false)

        // Check the message
        val language = prefs.getString("app_language", "it") ?: "it"
        Log.d("CHECK KEYWORDS", "Language: $language");
        val result = monitor.checkMessage(notification.text, language);

        // Handle result
        if (result == null)
            return;

        sendWarningNotification(notification, result)
    }

    private fun sendWarningNotification(notification: NotificationData, result: MonitorResult) {
        val channelId = "warning_notifications"
        val notificationId = when (result.category) {
            Category.SCAM -> 1001
            Category.CYBERBULLYING -> 1002
            Category.HATE_SPEECH -> 1003
            Category.BEST_PRACTICES -> 1004
            else -> 9999
        }

        val title = when (result.category) {
            Category.SCAM -> getString(R.string.possible_scam)
            Category.CYBERBULLYING -> getString(R.string.possible_cyberbullying)
            Category.HATE_SPEECH -> getString(R.string.possible_hate_speech)
            Category.BEST_PRACTICES -> getString(R.string.possible_best_practice)
            else -> ""
        }

        val text = when (result.category) {
            Category.SCAM -> getString(R.string.warning_scam)
            Category.CYBERBULLYING -> getString(R.string.warning_cyberbullying)
            Category.HATE_SPEECH -> getString(R.string.warning_hate_speech)
            Category.BEST_PRACTICES -> getString(R.string.warning_best_practice)
            else -> ""
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("WARNING_TYPE", result.category.toString())
            putExtra("WARNING_TEXT", text)
            putExtra("TIPS", result.tips)
            putExtra("NOTIFICATION_TITLE", notification.title)
            putExtra("NOTIFICATION_TEXT", notification.text)
        }
        val pendingIntent = PendingIntent.getActivity(this, notificationId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Sweeterbytes Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                description = getString(R.string.notification_warning)
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.icon_app)
            .setContentTitle(title)
            .setContentText(getString(R.string.touch_to_know_more))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(notificationId, notification)
    }

    private fun startForegroundService() {
        val channelId = "notification_listener_service"
        val channelName = "Notification Listener Service"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_LOW)
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle(getString(R.string.notification_service_running))
            .setContentText(getString(R.string.monitoring_notifications_in_the_background))
            .setSmallIcon(android.R.drawable.ic_notification_overlay)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        startForeground(1, notification)
    }
}

data class NotificationData(val packageName: String, val title: String, val text: String)
