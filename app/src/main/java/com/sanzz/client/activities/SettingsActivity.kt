package com.sanzz.client.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.sanzz.client.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarSettings.setNavigationOnClickListener {
            onBackPressed()
        }

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            // Logic to switch theme could be handled here using AppCompatDelegate
            val msg = if (isChecked) "Dark Mode Enabled" else "Dark Mode Disabled"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        binding.switchAutoUpdate.setOnCheckedChangeListener { _, isChecked ->
            val msg = if (isChecked) "Auto Update Enabled" else "Auto Update Disabled"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        binding.btnClearCache.setOnClickListener {
            cacheDir.deleteRecursively()
            Toast.makeText(this, "Cache Cleared", Toast.LENGTH_SHORT).show()
        }
    }
}
