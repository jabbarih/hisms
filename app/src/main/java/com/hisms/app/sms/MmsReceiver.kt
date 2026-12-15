package com.hisms.app.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.hisms.app.data.AppSettings

/**
 * MMS (pictures and files) is not downloaded: carriers in Iran do not deliver it reliably
 * without their own settings. The user is told that the message arrived and where to see it.
 */
class MmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.type != "application/vnd.wap.mms-message") return
        Notifications.showIncoming(
            context = context,
            title = "پیام تصویری",
            body = "یک پیام تصویری (MMS) رسید. در Hisms نمایش داده نمی‌شود؛ آن را در برنامه‌ی پیامک گوشی‌ات ببین.",
            code = null,
            settings = AppSettings(context),
            address = "",
            subId = -1
        )
    }
}
