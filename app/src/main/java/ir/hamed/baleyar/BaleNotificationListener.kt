package ir.hamed.baleyar

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

/** نسخه آزمایشی: فقط وجود گزینه پاسخ سریع در اعلان را تشخیص می‌دهد. */
class BaleNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val actions = sbn.notification.actions.orEmpty()
        val hasReplyAction = actions.any { it.remoteInputs?.isNotEmpty() == true }
        Log.i("BaleYarProbe", "package=${sbn.packageName}; hasRemoteReply=$hasReplyAction; actionCount=${actions.size}")
    }
}
