package com.phoneguard.app

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class PowerMenuAccessibilityService : AccessibilityService() {

    private val powerMenuPackages = setOf("com.android.systemui")

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // अब Lost Mode पर्खँदैन — सधैं सक्रिय रहन्छ
        if (!PrefsHelper.isSetupDone(this)) return
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val packageName = event.packageName?.toString() ?: return
        val className = event.className?.toString() ?: ""

        if (packageName in powerMenuPackages &&
            (className.contains("GlobalActions", ignoreCase = true) ||
             className.contains("PowerMenu", ignoreCase = true))
        ) {
            performGlobalAction(GLOBAL_ACTION_BACK)
            val intent = Intent(this, PinGateActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
        }
    }

    override fun onInterrupt() {}
}
