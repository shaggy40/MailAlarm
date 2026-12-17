package com.example.mailalarm

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat

/** Settings screen: choose which mails ring the alarm, grant access, test it. */
class MainActivity : Activity() {

    private lateinit var prefs: Prefs
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }
        fun label(t: String) = col.addView(TextView(this).apply {
            text = t; textSize = 15f; setTypeface(typeface, Typeface.BOLD); setPadding(0, 28, 0, 6)
        })
        fun hint(t: String) = col.addView(TextView(this).apply { text = t; textSize = 12f })
        fun field(value: String, h: String, multi: Boolean = true) = EditText(this).apply {
            setText(value); this.hint = h
            inputType = if (multi) InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        else InputType.TYPE_CLASS_NUMBER
        }.also { col.addView(it) }
        fun button(t: String, onClick: () -> Unit) = col.addView(Button(this).apply {
            text = t; setOnClickListener { onClick() }
        })

        status = TextView(this).apply { textSize = 15f; setPadding(0, 0, 0, 12) }
        col.addView(status)

        val enabled = Switch(this).apply { text = "Alarm enabled"; isChecked = prefs.enabled; textSize = 16f }
        col.addView(enabled)

        label("Senders (name or email)")
        hint("Comma-separated. Gmail shows the sender's NAME, so add the name too, e.g.  Rahul Sharma, alerts@hdfcbank.net")
        val senders = field(prefs.sendersRaw, "e.g. Boss Name, noreply@bank.com")

        label("Keywords in subject / preview")
        hint("Comma-separated. Leave empty to ring for ANY mail from the senders above.")
        val keywords = field(prefs.keywordsRaw, "e.g. urgent, interview, server down")

        label("Mail apps to watch (package names)")
        hint("Gmail = com.google.android.gm, Outlook = com.microsoft.office.outlook")
        val apps = field(prefs.appsRaw, Prefs.DEFAULT_APPS)

        label("Ring for how many minutes (if not stopped)")
        val minutes = field(prefs.ringMinutes.toString(), "2", multi = false)

        button("💾  SAVE") {
            prefs.enabled = enabled.isChecked
            prefs.sendersRaw = senders.text.toString()
            prefs.keywordsRaw = keywords.text.toString()
            prefs.appsRaw = apps.text.toString().ifBlank { Prefs.DEFAULT_APPS }
            prefs.ringMinutes = minutes.text.toString().toIntOrNull() ?: 2
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
            refresh()
        }
        button("1. Allow notification access") {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
        button("2. Allow full-screen alarm (Android 14+)") {
            if (Build.VERSION.SDK_INT >= 34) {
                startActivity(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                    android.net.Uri.parse("package:$packageName")))
            } else Toast.makeText(this, "Not needed on this Android version", Toast.LENGTH_SHORT).show()
        }
        button("3. Stop battery saver from killing the app") {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
        button("🔔  TEST ALARM") { AlarmPlayer.start(this, "Test alarm") }
        button("⏹  STOP ALARM") { AlarmPlayer.stop(this) }

        setContentView(ScrollView(this).apply { addView(col) })

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun refresh() {
        val access = NotificationManagerCompat.getEnabledListenerPackages(this).contains(packageName)
        val rules = prefs.senders.isNotEmpty() || prefs.keywords.isNotEmpty()
        status.text = when {
            !access -> "⚠️ Notification access is OFF — tap button 1."
            !rules -> "⚠️ Add at least one sender or keyword, then Save."
            !prefs.enabled -> "⏸ Alarm is disabled."
            else -> "✅ Watching for matching mail."
        }
    }
}
