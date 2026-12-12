package com.phoneguard.app

import android.content.Context
import android.content.Intent
import com.google.android.gms.location.LocationServices

object SecurityActions {

    fun triggerIntruderAlert(context: Context) {
        val trustedNumber = PrefsHelper.getTrustedNumbers(context).firstOrNull() ?: return

        // तत्काल अलर्ट SMS
        try {
            val smsManager = android.telephony.SmsManager.getDefault()
            smsManager.sendTextMessage(
                trustedNumber, null,
                "चेतावनी: तपाईंको फोनमा गलत PIN पटक-पटक हालिएको छ।",
                null, null
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // लोकेसन पठाउने
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val link = "https://maps.google.com/?q=${location.latitude},${location.longitude}"
                    val smsManager = android.telephony.SmsManager.getDefault()
                    smsManager.sendTextMessage(trustedNumber, null, "लोकेसन: $link", null, null)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // फोटो खिचेर फोनमा सुरक्षित (पठाउने भाग अर्को चरणमा)
        CameraHelper.captureSilentPhoto(context) { file ->
            if (file != null) {
                // अहिलेलाई फोनमै सुरक्षित रहन्छ। इन्टरनेट जोडिएपछि पठाउने भाग अर्को चरणमा थपिनेछ।
            }
        }

        // अलार्म बजाउने
        val intent = Intent(context, GuardService::class.java)
        androidx.core.content.ContextCompat.startForegroundService(context, intent)
    }
}
