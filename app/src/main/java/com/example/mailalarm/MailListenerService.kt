package com.example.mailalarm

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Android calls this whenever any app posts a notification.
 * We look only at mail apps, and ring the alarm when a notification matches the rules.
 */
class MailListenerService : NotificationListenerService() {

    private val recent = ArrayDeque<String>()   // avoid ringing twice for the same mail

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val prefs = Prefs(this)
        if (!prefs.enabled) return
        if (sbn.packageName.lowercase() !in prefs.apps) return

        val n = sbn.notification ?: return
        // Skip the "3 new messages" group header; individual mails come as their own notifications.
        if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val e = n.extras
        val title = e.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val lines = e.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.map { it.toString() }.orEmpty()
        val others = listOf(
            e.getCharSequence(Notification.EXTRA_TEXT),
            e.getCharSequence(Notification.EXTRA_BIG_TEXT),
            e.getCharSequence(Notification.EXTRA_SUB_TEXT),
            e.getCharSequence(Notification.EXTRA_SUMMARY_TEXT),
        ).mapNotNull { it?.toString() }

        val senderText = (listOf(title) + lines).joinToString(" ").lowercase()
        val allText = (listOf(title) + lines + others).joinToString(" ").lowercase()

        if (!Rules.matches(prefs, senderText, allText)) return

        val sig = sbn.packageName + "|" + allText.hashCode()
        if (sig in recent) return
        recent.addLast(sig)
        if (recent.size > 50) recent.removeFirst()

        AlarmPlayer.start(applicationContext, title.ifBlank { "Matching email" })
    }
}
