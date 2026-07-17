package com.sanzz.client.activities

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sanzz.client.adapter.ServerAdapter
import com.sanzz.client.databinding.ActivityMainBinding
import com.sanzz.client.databinding.DialogAddServerBinding
import com.sanzz.client.databinding.DialogDownloadChoiceBinding
import com.sanzz.client.model.SampServer
import kotlinx.coroutines.*
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var serverAdapter: ServerAdapter
    private val serverList = mutableListOf<SampServer>()

    private val STORAGE_PERMISSION_CODE = 100
    private var isDownloading = false
    private var selectedServerToPlay: SampServer? = null

    // Ganti URL ini dengan link download file ZIP GTA SA Lite & Full asli Anda nantinya.
    private val URL_CLIENT_LITE = "https://example.com/download/gtasa_lite.zip"
    private val URL_CLIENT_FULL = "https://example.com/download/gtasa_full.zip"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadServers()
        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        val prefs = getSharedPreferences("SanzzPrefs", Context.MODE_PRIVATE)
        val savedName = prefs.getString("nickname", "Player_Sanzz")
        binding.etNickname.setText(savedName)

        serverAdapter = ServerAdapter(serverList) { server ->
            selectedServerToPlay = server
            checkAndPlay()
        }
        binding.rvServers.layoutManager = LinearLayoutManager(this)
        binding.rvServers.adapter = serverAdapter
    }

    private fun loadServers() {
        val prefs = getSharedPreferences("SanzzPrefs", Context.MODE_PRIVATE)
        val json = prefs.getString("servers", null)
        if (json != null) {
            val type = object : TypeToken<List<SampServer>>() {}.type
            val savedList: List<SampServer> = Gson().fromJson(json, type)
            serverList.clear()
            serverList.addAll(savedList)
        } else {
            // Default Server
            serverList.add(SampServer("Sanzz Roleplay", "127.0.0.1", 7777))
        }
    }

    private fun saveServers() {
        val prefs = getSharedPreferences("SanzzPrefs", Context.MODE_PRIVATE)
        prefs.edit().putString("servers", Gson().toJson(serverList)).apply()
    }

    private fun saveNickname() {
        val nickname = binding.etNickname.text.toString().trim()
        val prefs = getSharedPreferences("SanzzPrefs", Context.MODE_PRIVATE)
        prefs.edit().putString("nickname", nickname).apply()
    }

    private fun setupListeners() {
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.fabAddServer.setOnClickListener {
            showAddServerDialog()
        }
    }

    private fun showAddServerDialog() {
        val dialogBinding = DialogAddServerBinding.inflate(LayoutInflater.from(this))
        
        MaterialAlertDialogBuilder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Add") { _, _ ->
                val name = dialogBinding.etServerName.text.toString().trim()
                val ip = dialogBinding.etServerIp.text.toString().trim()
                val portStr = dialogBinding.etServerPort.text.toString().trim()
                val port = if (portStr.isNotEmpty()) portStr.toInt() else 7777

                if (name.isNotEmpty() && ip.isNotEmpty()) {
                    serverList.add(SampServer(name, ip, port))
                    saveServers()
                    serverAdapter.updateData(serverList)
                } else {
                    Toast.makeText(this, "Name and IP cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun checkAndPlay() {
        if (!hasStoragePermission()) {
            requestStoragePermission()
            return
        }

        val nickname = binding.etNickname.text.toString().trim()
        if (nickname.isEmpty() || !nickname.contains("_")) {
            Toast.makeText(this, "Nickname must be Firstname_Lastname format!", Toast.LENGTH_LONG).show()
            return
        }
        saveNickname()

        val saDir = File(Environment.getExternalStorageDirectory(), "Android/data/com.rockstargames.gtasa")
        if (saDir.exists()) {
            writeSampSettings()
            launchGTA()
        } else {
            showDownloadOptions()
        }
    }

    private fun showDownloadOptions() {
        if (isDownloading) {
            Toast.makeText(this, "Sedang mengunduh client...", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogBinding = DialogDownloadChoiceBinding.inflate(LayoutInflater.from(this))
        val dialog = MaterialAlertDialogBuilder(this)
            .setView(dialogBinding.root)
            .setCancelable(true)
            .create()

        dialogBinding.btnLiteVersion.setOnClickListener {
            dialog.dismiss()
            startDownloadClient(URL_CLIENT_LITE, "Mendownload Client LITE...")
        }

        dialogBinding.btnFullVersion.setOnClickListener {
            dialog.dismiss()
            startDownloadClient(URL_CLIENT_FULL, "Mendownload Client FULL...")
        }

        dialog.show()
    }

    private fun startDownloadClient(url: String, statusText: String) {
        if (isDownloading) return
        isDownloading = true
        
        binding.layoutDownload.visibility = View.VISIBLE
        binding.tvDownloadStatus.text = statusText
        
        CoroutineScope(Dispatchers.Main).launch {
            // Simulasi proses download (UI Progress Bar)
            // Di produksi nyata, gunakan DownloadManager atau Retrofit Streaming untuk mengunduh dan mengekstrak .zip ke Android/data/
            for (i in 1..100) {
                delay(100) // delay lebih lama untuk simulasi file besar
                binding.progressBar.progress = i
                binding.tvProgress.text = "$i%"
            }
            
            isDownloading = false
            binding.layoutDownload.visibility = View.GONE
            Toast.makeText(this@MainActivity, "Download Selesai & Diekstrak!", Toast.show_LONG).show()
            
            // Simulasi pembuatan folder game
            val saDir = File(Environment.getExternalStorageDirectory(), "Android/data/com.rockstargames.gtasa")
            saDir.mkdirs() 
            
            writeSampSettings()
            launchGTA()
        }
    }

    private fun writeSampSettings() {
        val server = selectedServerToPlay ?: return
        val nickname = binding.etNickname.text.toString().trim()
        
        try {
            val sampDir = File(Environment.getExternalStorageDirectory(), "Android/data/com.rockstargames.gtasa/files/SAMP")
            if (!sampDir.exists()) {
                sampDir.mkdirs()
            }
            val settingsFile = File(sampDir, "settings.ini")
            
            val content = """
                # SA-MP Android Settings
                host = ${server.ip}
                port = ${server.port}
                name = $nickname
            """.trimIndent()
            
            settingsFile.writeText(content)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Failed to write settings.ini", Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchGTA() {
        Toast.makeText(this, "Launching GTA SA:MP...", Toast.LENGTH_SHORT).show()
        val launchIntent = packageManager.getLaunchIntentForPackage("com.rockstargames.gtasa")
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            Toast.makeText(this, "APK GTA SA belum terinstal!", Toast.LENGTH_LONG).show()
        }
    }

    private fun hasStoragePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val intent = Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.addCategory("android.intent.category.DEFAULT")
                intent.data = Uri.parse(String.format("package:%s", applicationContext.packageName))
                startActivityForResult(intent, STORAGE_PERMISSION_CODE)
            } catch (e: Exception) {
                val intent = Intent()
                intent.action = android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION
                startActivityForResult(intent, STORAGE_PERMISSION_CODE)
            }
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE),
                STORAGE_PERMISSION_CODE
            )
        }
    }
}
