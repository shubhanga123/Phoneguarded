package com.phoneguard.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // फोन अन हुनासाथ केही गर्नुपर्दैन; SmsReceiver र Accessibility सेवा
            // सिस्टमले आफैँ सक्रिय राख्छ। यो फाइल भविष्यमा सुरुवाती जाँचका लागि राखिएको हो।
        }
    }
}
