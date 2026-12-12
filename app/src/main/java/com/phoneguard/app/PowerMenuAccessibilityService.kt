package com.phoneguard.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class PowerMenuAccessibilityService : AccessibilityService() {

    private var lastUnlockTime: Long = 0
    private val unlockGraceMillis = 5000L // सही पिन हालेपछि ५ सेकेन्ड छुट

    // यी प्याकेज नामहरूले पावर मेनु/ग्लोबल एक्सन देखाउँदा देखिन्छन् (फोन कम्पनी अनुसार फरक हुन सक्छ)
    private val powerMenuPackages = setOf(
        "com.android.systemui"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!PrefsHelper.isLostModeActive(this)) return
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return
        val className = event.className?.toString() ?: ""

        // systemui बाट कुनै नयाँ विन्डो देखियो र हामी छुटको समयभित्र छैनौँ भने, शंकास्पद मान्ने
        if (packageName in powerMenuPackages &&
            System.currentTimeMillis() - lastUnlockTime > unlockGraceMillis
        ) {
            // ग्लोबल एक्सन (पावर मेनु/रिसेन्ट्स) देखिन सक्ने संकेत भेटिए फिर्ता जाने
            if (className.contains("GlobalActions", ignoreCase = true) ||
                className.contains("PowerMenu", ignoreCase = true)
            ) {
                performGlobalAction(GLOBAL_ACTION_BACK)
                bringBackLostScreen()
            }
        }
    }

    fun markUnlocked() {
        lastUnlockTime = System.currentTimeMillis()
    }

    private fun bringBackLostScreen() {
        val intent = Intent(this, LostModeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
    }

    override fun onInterrupt() {}
}
