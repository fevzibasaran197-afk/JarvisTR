package com.jarvis.tr

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvAccessibilityStatus: TextView
    private lateinit var tvVoiceStatus: TextView
    private lateinit var tvLastCommand: TextView
    private lateinit var btnToggleVoice: Button

    private val PERM_REQUEST_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvAccessibilityStatus = findViewById(R.id.tvAccessibilityStatus)
        tvVoiceStatus = findViewById(R.id.tvVoiceStatus)
        tvLastCommand = findViewById(R.id.tvLastCommand)
        btnToggleVoice = findViewById(R.id.btnToggleVoice)

        val btnEnableAccessibility = findViewById<Button>(R.id.btnEnableAccessibility)
        val etTestCommand = findViewById<EditText>(R.id.etTestCommand)
        val btnRunTest = findViewById<Button>(R.id.btnRunTest)

        btnEnableAccessibility.setOnClickListener {
            Toast.makeText(
                this,
                "Yüklü Uygulamalar > Jarvis TR Ekran Kontrolü seçeneğini açın.",
                Toast.LENGTH_LONG
            ).show()
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        btnToggleVoice.setOnClickListener {
            if (!hasRequiredPermissions()) {
                requestRequiredPermissions()
                return@setOnClickListener
            }
            if (JarvisVoiceService.isRunning) {
                stopService(Intent(this, JarvisVoiceService::class.java))
            } else {
                val serviceIntent = Intent(this, JarvisVoiceService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(serviceIntent)
                } else {
                    startService(serviceIntent)
                }
            }
            window.decorView.postDelayed({ updateStatusUI() }, 300)
        }

        btnRunTest.setOnClickListener {
            val cmd = etTestCommand.text.toString().trim()
            if (cmd.isEmpty()) {
                Toast.makeText(this, "Lütfen bir komut yazın", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val result = CommandProcessor.process(this, cmd)
            tvLastCommand.text = "Son komut: $cmd -> $result"
            Toast.makeText(this, result, Toast.LENGTH_SHORT).show()
        }

        CommandProcessor.onCommandListener = { cmd, reply ->
            runOnUiThread {
                tvLastCommand.text = "Son komut: $cmd\nYanıt: $reply"
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatusUI()
    }

    private fun updateStatusUI() {
        val accActive = JarvisAccessibilityService.instance != null
        tvAccessibilityStatus.text =
            if (accActive) "Erişilebilirlik İzni: AKTİF ✓" else "Erişilebilirlik İzni: Kapalı"
        tvAccessibilityStatus.setTextColor(if (accActive) 0xFF00E676.toInt() else 0xFFFF6B6B.toInt())

        val voiceActive = JarvisVoiceService.isRunning
        tvVoiceStatus.text =
            if (voiceActive) "Sesli Dinleme: AKTİF ✓" else "Sesli Dinleme: Kapalı"
        tvVoiceStatus.setTextColor(if (voiceActive) 0xFF00E676.toInt() else 0xFFFF6B6B.toInt())
        btnToggleVoice.text =
            if (voiceActive) "Dinlemeyi Durdur" else "2. Hey Jarvis Dinlemeyi Başlat"
    }

    private fun hasRequiredPermissions(): Boolean {
        val micOk = ContextCompat.checkSelfPermission(
            this, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        val notifOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else true
        return micOk && notifOk
    }

    private fun requestRequiredPermissions() {
        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        ActivityCompat.requestPermissions(this, perms.toTypedArray(), PERM_REQUEST_CODE)
    }
}
