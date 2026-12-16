package com.hisms.app.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** The stop button of the computer-control notification. */
class RemoteStopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        RemoteServer.stop()
    }
}
