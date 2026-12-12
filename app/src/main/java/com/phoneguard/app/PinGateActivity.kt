package com.phoneguard.app

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class PinGateActivity : AppCompatActivity() {

    private lateinit var pinInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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

        setContentView(buildLayout())
    }

    private fun buildLayout(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.BLACK)
            setPadding(60, 300, 60, 60)
        }

        layout.addView(TextView(this).apply {
            text = "Enter PIN to turn off this phone"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 20f
            gravity = android.view.Gravity.CENTER
        })

        pinInput = EditText(this).apply {
            hint = "PIN"
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.GRAY)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        layout.addView(pinInput)

        layout.addView(Button(this).apply {
            text = "Confirm"
            setOnClickListener { checkPin() }
        })

        layout.addView(Button(this).apply {
            text = "Cancel"
            setOnClickListener { finish() }
        })

        return layout
    }

    private fun checkPin() {
        val entered = pinInput.text.toString()
        if (entered == PrefsHelper.getPin(this)) {
            PrefsHelper.resetWrongPinCount(this)
            Toast.makeText(this, "PIN correct. You can power off now.", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            val count = PrefsHelper.incrementWrongPinCount(this)
            Toast.makeText(this, "Wrong PIN", Toast.LENGTH_SHORT).show()
            pinInput.text.clear()

            if (count >= 2) {
                SecurityActions.triggerIntruderAlert(this)
            }
        }
    }
}
