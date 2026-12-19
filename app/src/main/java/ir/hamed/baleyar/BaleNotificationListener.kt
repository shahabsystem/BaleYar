package ir.hamed.baleyar

import android.app.Notification
import android.app.Notification.Action
import android.app.NotificationManager
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log

class BaleNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val p = getSharedPreferences("baleyar", Context.MODE_PRIVATE)
        if (!p.getBoolean("enabled", false)) return
        val wanted = p.getString("bale_package", "ir.nasim")?.trim().orEmpty()
        if (wanted.isNotEmpty() && sbn.packageName != wanted) return
        if (sbn.packageName == packageName || sbn.isGroup || sbn.notification.flags and Notification.FLAG_ONGOING_EVENT != 0) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val big = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val message = (big.ifBlank { text }).trim()
        if (title.isBlank() || message.isBlank() || message.length > 2000) return

        val id = "${sbn.packageName}:${sbn.key}"
        if (p.getString("replied_$id", "") == message) return
        val replyAction = sbn.notification.actions?.firstOrNull { action ->
            action.remoteInputs?.any { it.allowFreeFormInput || it.choices.isNotEmpty() } == true
        } ?: return
        val input = replyAction.remoteInputs?.firstOrNull { it.allowFreeFormInput || it.choices.isNotEmpty() } ?: return

        Thread {
            val mode = p.getString("mode", "standalone") ?: "standalone"
            val answer = if (mode == "ai") ReplyEngine.aiReply(this, message) else ReplyEngine.standaloneReply(this, message)
            if (answer.isNullOrBlank()) {
                Log.w("BaleYar", "No reply generated; AI credentials/network may be unavailable")
                return@Thread
            }
            try {
                val intent = Intent()
                val results = android.os.Bundle().apply { putCharSequence(input.resultKey, answer) }
                RemoteInput.addResultsToIntent(arrayOf(input), intent, results)
                replyAction.actionIntent.send(this, 0, intent)
                p.edit().putString("replied_$id", message).apply()
                Log.i("BaleYar", "Reply action sent for notification ${sbn.id}")
            } catch (e: Exception) {
                Log.e("BaleYar", "Reply send failed: ${e.message}")
            }
        }.start()
    }
}
