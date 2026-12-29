package com.nova.ioslauncher.services

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.nova.ioslauncher.domain.NotificationPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Authorized NotificationListenerService.
 * Only receives notifications when the user explicitly grants Notification Access in Android Settings.
 * All data remains strictly in memory on the device.
 */
class NovaNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        _isConnected.value = true
        refreshActiveNotifications()
    }

    override fun onListenerDisconnected() {
        _isConnected.value = false
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        refreshActiveNotifications()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        refreshActiveNotifications()
    }

    private fun refreshActiveNotifications() {
        runCatching {
            val pm = packageManager
            val list = activeNotifications
                ?.filter { sbn ->
                    val flags = sbn.notification.flags
                    (flags and Notification.FLAG_ONGOING_EVENT) == 0 &&
                        sbn.packageName != packageName
                }
                ?.sortedByDescending { it.postTime }
                ?.take(25)
                ?.mapNotNull { sbn ->
                    val extras = sbn.notification.extras
                    val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                    val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
                    if (title.isEmpty() && text.isEmpty()) return@mapNotNull null
                    val appLabel = runCatching {
                        pm.getApplicationLabel(pm.getApplicationInfo(sbn.packageName, 0)).toString()
                    }.getOrDefault(sbn.packageName)
                    NotificationPreview(
                        key = sbn.key,
                        packageName = sbn.packageName,
                        appLabel = appLabel,
                        title = title.ifEmpty { appLabel },
                        text = text,
                        postTime = sbn.postTime
                    )
                }.orEmpty()
            _notifications.value = list
            _badgeCounts.value = list.groupingBy { it.packageName }.eachCount()
        }
    }

    companion object {
        private val _notifications = MutableStateFlow<List<NotificationPreview>>(emptyList())
        val notifications: StateFlow<List<NotificationPreview>> = _notifications.asStateFlow()

        private val _badgeCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
        val badgeCounts: StateFlow<Map<String, Int>> = _badgeCounts.asStateFlow()

        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        fun isPermissionGranted(context: Context): Boolean {
            val flat = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val component = ComponentName(context, NovaNotificationListenerService::class.java)
            return flat.split(":").any {
                ComponentName.unflattenFromString(it) == component
            }
        }
    }
}
