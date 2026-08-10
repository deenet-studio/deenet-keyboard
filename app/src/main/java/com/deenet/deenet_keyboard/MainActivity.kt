package com.deenet.deenet_keyboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var btnSettings: Button
    private lateinit var btnChoose: Button
    private lateinit var btnPhysical: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupUI()
    }

    private fun setupUI() {
        statusText = findViewById(R.id.statusText)
        btnSettings = findViewById(R.id.toggleButton)
        btnChoose = findViewById(R.id.layoutSettings)
        btnPhysical = findViewById(R.id.btn_physical_setup)

        // Setup Actions
        btnSettings.setOnClickListener {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }

        btnChoose.setOnClickListener {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }

        btnPhysical.setOnClickListener {
            try {
                startActivity(Intent("android.settings.HARD_KEYBOARD_SETTINGS"))
            } catch (e: Exception) {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        }

        // Social & Support Actions
        findViewById<Button>(R.id.btn_telegram).setOnClickListener {
            openUrl(getString(R.string.url_telegram))
        }

        findViewById<Button>(R.id.btn_website).setOnClickListener {
            openUrl(getString(R.string.url_website))
        }

        findViewById<Button>(R.id.btn_support).setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:${getString(R.string.support_email)}")
                putExtra(Intent.EXTRA_SUBJECT, "DeeNet Keyboard Support")
            }
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Почта: ${getString(R.string.support_email)}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "URL: $url", Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        val isEnabled = imm.enabledInputMethodList.any { it.packageName == packageName }
        val currentIme = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        val isActive = currentIme?.contains(packageName) == true

        when {
            !isEnabled -> {
                statusText.setText(R.string.step_1_enable)
                statusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
            }
            !isActive -> {
                statusText.setText(R.string.step_2_select)
                statusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_orange_dark))
            }
            else -> {
                statusText.setText(R.string.setup_ready)
                statusText.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            }
        }
    }
}
