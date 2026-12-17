package com.example.mailalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Handles the STOP button on the alarm notification. */
class StopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AlarmPlayer.stop(context)
    }
}
