package com.phoneguard.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.core.content.ContextCompat

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        for (msg in messages) {
            val sender = msg.originatingAddress ?: continue
            val body = msg.messageBody?.trim() ?: continue

            // सन्देश पठाउने नम्बर विश्वासिला सूचीमा छ कि जाँच्ने
            val trustedNumbers = PrefsHelper.getTrustedNumbers(context)
            val isTrusted = trustedNumbers.any { normalize(it) == normalize(sender) }
            if (!isTrusted) continue

            // कोड जाँच्ने (एउटै कोडले सबै काम गर्छ: अलार्म + लोकेसन + LOST मोड)
            if (CodeUtil.isValidCode(context, body)) {
                startGuardService(context, sender)
            }
        }
    }

    private fun normalize(number: String): String =
        number.filter { it.isDigit() }.takeLast(10)

    private fun startGuardService(context: Context, requesterNumber: String) {
        val serviceIntent = Intent(context, GuardService::class.java).apply {
            putExtra("requester_number", requesterNumber)
        }
        ContextCompat.startForegroundService(context, serviceIntent)
    }
}
