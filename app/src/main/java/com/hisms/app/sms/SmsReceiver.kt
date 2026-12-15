package com.hisms.app.sms

import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.hisms.app.data.AppSettings
import com.hisms.app.data.Categorizer
import com.hisms.app.data.ContactsResolver
import com.hisms.app.data.phoneKey

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) return

        val parts = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (parts.isEmpty()) return

        val address = parts.firstNotNullOfOrNull { it.originatingAddress }?.takeIf { it.isNotBlank() } ?: return
        val body = parts.joinToString("") { it.messageBody ?: "" }
        val time = parts[0].timestampMillis
        val subId = intent.getIntExtra("subscription", intent.getIntExtra("android.telephony.extra.SUBSCRIPTION_INDEX", -1))

        val settings = AppSettings(context)
        if (settings.isBlocked(address)) return

        val chatOpen = ActiveChat.visible && ActiveChat.address != null &&
            phoneKey(ActiveChat.address!!) == phoneKey(address)
        val values = ContentValues().apply {
            put(Telephony.Sms.ADDRESS, address)
            put(Telephony.Sms.BODY, body)
            put(Telephony.Sms.DATE, time)
            put(Telephony.Sms.READ, if (chatOpen) 1 else 0)
            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_INBOX)
            if (subId >= 0) put(Telephony.Sms.SUBSCRIPTION_ID, subId)
        }
        context.contentResolver.insert(Telephony.Sms.Inbox.CONTENT_URI, values)

        val code = Categorizer.extractOtp(body)
        val title = ContactsResolver(context).nameFor(address) ?: address

        if (!settings.isMuted(address)) {
            Notifications.showIncoming(
                context, title, body, code, settings,
                address = address,
                subId = subId
            )
        }
    }
}
