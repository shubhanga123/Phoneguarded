package com.phoneguard.app

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class LostModeActivity : AppCompatActivity() {

    private lateinit var pinInput: EditText
    private var requesterNumber: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // लक स्क्रिनमाथि देखिने बनाउने
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)

        requesterNumber = intent.getStringExtra("requester_number") ?: ""

        setContentView(buildLayout())
    }

    private fun buildLayout(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.BLACK)
            setPadding(60, 200, 60, 60)
        }

        val messageText = TextView(this).apply {
            text = PrefsHelper.getReturnMessage(this@LostModeActivity)
            setTextColor(android.graphics.Color.WHITE)
            textSize = 22f
            gravity = android.view.Gravity.CENTER
        }

        val contactText = TextView(this).apply {
            text = "\nसम्पर्क: ${PrefsHelper.getTrustedNumbers(this@LostModeActivity).firstOrNull() ?: ""}"
            setTextColor(android.graphics.Color.LTGRAY)
            textSize = 16f
            gravity = android.view.Gravity.CENTER
        }

        pinInput = EditText(this).apply {
            hint = "पिन हाल्नुहोस्"
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.GRAY)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }

        val unlockButton = Button(this).apply {
            text = "बन्द गर्नुहोस्"
            setOnClickListener {
                val entered = pinInput.text.toString()
                if (entered == PrefsHelper.getPin(this@LostModeActivity)) {
                    stopService(android.content.Intent(this@LostModeActivity, GuardService::class.java))
                    PrefsHelper.setLostModeActive(this@LostModeActivity, false)
                    finish()
                } else {
                    Toast.makeText(this@LostModeActivity, "गलत पिन", Toast.LENGTH_SHORT).show()
                    pinInput.text.clear()
                }
            }
        }

        layout.addView(messageText)
        layout.addView(contactText)
        layout.addView(pinInput)
        layout.addView(unlockButton)
        return layout
    }

    // ब्याक बटन थिचेर यो स्क्रिनबाट उम्कन नपाइने
    override fun onBackPressed() {
        // जानाजान केही नगर्ने — चोरलाई ब्याकले उम्कन नदिने
    }
}
