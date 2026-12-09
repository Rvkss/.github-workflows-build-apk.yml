package com.oneui95.islandlauncher

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val tvOffsetLabel: TextView = findViewById(R.id.tvOffsetLabel)
        val seekOffset: SeekBar = findViewById(R.id.seekIslandOffset)
        val switchOverlay: Switch = findViewById(R.id.switchOverlayService)
        val etCity: EditText = findViewById(R.id.etCityName)
        val etLat: EditText = findViewById(R.id.etLat)
        val etLon: EditText = findViewById(R.id.etLon)

        val currentOffset = Prefs.getIslandOffsetDp(this)
        seekOffset.progress = currentOffset
        tvOffsetLabel.text = "Island Top Offset: $currentOffset dp"

        seekOffset.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                tvOffsetLabel.text = "Island Top Offset: $progress dp"
                Prefs.setIslandOffsetDp(this@SettingsActivity, progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        switchOverlay.isChecked = Prefs.isOverlayEnabled(this)
        switchOverlay.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && !Settings.canDrawOverlays(this)) {
                switchOverlay.isChecked = false
                Toast.makeText(this, "Grant Display Over Other Apps first", Toast.LENGTH_SHORT).show()
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else {
                Prefs.setOverlayEnabled(this, isChecked)
                val svc = Intent(this, IslandOverlayService::class.java)
                if (isChecked) startService(svc) else stopService(svc)
            }
        }

        etCity.setText(Prefs.getCity(this))
        etLat.setText(Prefs.getLat(this))
        etLon.setText(Prefs.getLon(this))

        findViewById<Button>(R.id.btnNotifAccess).setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        findViewById<Button>(R.id.btnOverlayAccess).setOnClickListener {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }

        findViewById<Button>(R.id.btnDefaultLauncher).setOnClickListener {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        }

        findViewById<Button>(R.id.btnSaveSettings).setOnClickListener {
            Prefs.saveWeatherLocation(
                this,
                etCity.text.toString().trim(),
                etLat.text.toString().trim(),
                etLon.text.toString().trim()
            )
            Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
