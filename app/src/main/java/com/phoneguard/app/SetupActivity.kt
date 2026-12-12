package com.phoneguard.app

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class SetupActivity : AppCompatActivity() {

    private lateinit var pinInput: EditText
    private lateinit var numbersInput: EditText
    private lateinit var messageInput: EditText
    private lateinit var codeModeSwitch: Switch
    private lateinit var statusText: TextView

    private val requiredPermissions = arrayOf(
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.SEND_SMS,
        Manifest.permission.READ_SMS,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.CAMERA,
        Manifest.permission.READ_PHONE_STATE
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(buildLayout())
        checkStatus()
    }

    private fun buildLayout(): ScrollView {
        val scroll = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 80, 50, 50)
        }

        layout.addView(TextView(this).apply {
            text = "Phone Guard सेटअप"
            textSize = 24f
        })

        layout.addView(TextView(this).apply {
            text = "\nगोप्य पिन (कम्तीमा ४ अंक):"
        })
        pinInput = EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        layout.addView(pinInput)

        layout.addView(TextView(this).apply {
            text = "\nसमयआधारित कोड प्रयोग गर्ने?"
        })
        codeModeSwitch = Switch(this)
        layout.addView(codeModeSwitch)

        layout.addView(TextView(this).apply {
            text = "\nविश्वासिला नम्बरहरू (अल्पविरामले छुट्याउनुहोस्):"
        })
        numbersInput = EditText(this).apply {
            hint = "9800000000, 9810000000"
        }
        layout.addView(numbersInput)

        layout.addView(TextView(this).apply {
            text = "\nफोन हराएको सन्देश:"
        })
        messageInput = EditText(this).apply {
            setText("यो फोन हराएको छ। कृपया फिर्ता गर्नुहोस्।")
        }
        layout.addView(messageInput)

        layout.addView(Button(this).apply {
            text = "सेटिङ सुरक्षित गर्नुहोस्"
            setOnClickListener { saveSettings() }
        })

        layout.addView(TextView(this).apply {
            text = "\n--- अनुमतिहरू ---"
            textSize = 18f
        })

        layout.addView(Button(this).apply {
            text = "सबै साधारण अनुमति माग्नुहोस्"
            setOnClickListener { requestAllPermissions() }
        })

        layout.addView(Button(this).apply {
            text = "Accessibility सेवा खोल्नुहोस्"
            setOnClickListener { openAccessibilitySettings() }
        })

        layout.addView(Button(this).apply {
            text = "Device Admin सक्रिय गर्नुहोस्"
            setOnClickListener { requestDeviceAdmin() }
        })

        layout.addView(Button(this).apply {
            text = "ब्याट्री बचतबाट छुट माग्नुहोस्"
            setOnClickListener { requestBatteryOptExemption() }
        })

        layout.addView(Button(this).apply {
            text = "'अरू एपमाथि देखाउने' अनुमति दिनुहोस्"
            setOnClickListener { openOverlaySettings() }
        })

        statusText = TextView(this).apply {
            text = ""
            setPadding(0, 40, 0, 0)
        }
        layout.addView(statusText)

        scroll.addView(layout)
        return scroll
    }
