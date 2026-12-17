package com.example.mailalarm

import android.content.Context

/** Saved settings: which mail should trigger the alarm. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("mail_alarm", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = sp.getBoolean("enabled", true)
        set(v) = sp.edit().putBoolean("enabled", v).apply()

    /** Comma-separated sender names or addresses, e.g. "Boss Name, alerts@bank.com" */
    var sendersRaw: String
        get() = sp.getString("senders", "") ?: ""
        set(v) = sp.edit().putString("senders", v).apply()

    /** Comma-separated words that must appear in subject/preview, e.g. "urgent, OTP, server down" */
    var keywordsRaw: String
        get() = sp.getString("keywords", "") ?: ""
        set(v) = sp.edit().putString("keywords", v).apply()

    /** Comma-separated app package names to watch. */
    var appsRaw: String
        get() = sp.getString("apps", DEFAULT_APPS) ?: DEFAULT_APPS
        set(v) = sp.edit().putString("apps", v).apply()

    /** How long the alarm rings if nobody stops it (minutes). */
    var ringMinutes: Int
        get() = sp.getInt("ring_minutes", 2)
        set(v) = sp.edit().putInt("ring_minutes", v).apply()

    val senders get() = split(sendersRaw)
    val keywords get() = split(keywordsRaw)
    val apps get() = split(appsRaw).toSet()

    private fun split(s: String) =
        s.split(",", "\n").map { it.trim().lowercase() }.filter { it.isNotEmpty() }

    companion object {
        const val DEFAULT_APPS =
            "com.google.android.gm, com.microsoft.office.outlook, com.yahoo.mobile.client.android.mail, " +
            "com.samsung.android.email.provider, ch.protonmail.android"
    }
}

object Rules {
    /**
     * Alarm only when at least one filter is set and every filter that is set matches.
     *  - sender filter: any sender term found in the sender line (notification title / inbox lines)
     *  - keyword filter: any keyword found anywhere in the notification text
     */
    fun matches(p: Prefs, senderText: String, allText: String): Boolean {
        val senders = p.senders
        val keywords = p.keywords
        if (senders.isEmpty() && keywords.isEmpty()) return false
        val senderOk = senders.isEmpty() || senders.any { senderText.contains(it) }
        val keywordOk = keywords.isEmpty() || keywords.any { allText.contains(it) }
        return senderOk && keywordOk
    }
}
