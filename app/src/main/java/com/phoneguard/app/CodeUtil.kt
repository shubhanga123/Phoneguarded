package com.phoneguard.app

import java.util.concurrent.TimeUnit

object CodeUtil {

    // समयआधारित कोड: पिन + हालको १० मिनेटको स्लट जोडेर बनाउँछ,
    // ताकि पुरानो SMS देखेर दोहोर्याउन नसकियोस्।
    private fun currentSlot(): Long {
        val tenMinutes = TimeUnit.MINUTES.toMillis(10)
        return System.currentTimeMillis() / tenMinutes
    }

    fun generateTimeBasedCode(pin: String): String {
        val slot = currentSlot()
        val raw = "$pin-$slot"
        val hash = raw.hashCode()
        // ६ अंकको सजिलो कोड बनाउने
        val code = Math.abs(hash) % 1000000
        return String.format("%06d", code)
    }

    // अघिल्लो र अर्को स्लट पनि स्वीकार्ने, ताकि SMS पुग्न ढिलो भए पनि काम गरोस्
    fun isValidTimeBasedCode(pin: String, incomingCode: String): Boolean {
        val slot = currentSlot()
        for (offset in -1..1) {
            val raw = "$pin-${slot + offset}"
            val hash = raw.hashCode()
            val expected = String.format("%06d", Math.abs(hash) % 1000000)
            if (expected == incomingCode) return true
        }
        return false
    }

    fun isValidCode(ctx: android.content.Context, incomingCode: String): Boolean {
        val pin = PrefsHelper.getPin(ctx)
        if (pin.isEmpty()) return false
        return if (PrefsHelper.isTimeBasedCode(ctx)) {
            isValidTimeBasedCode(pin, incomingCode)
        } else {
            pin == incomingCode
        }
    }
}
