package com.sanzz.client.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.sanzz.client.R
import com.sanzz.client.databinding.ActivityMainBinding
import com.sanzz.client.network.RetrofitClient
import com.sanzz.client.repository.MainRepository
import com.sanzz.client.viewmodel.MainViewModel
import com.sanzz.client.viewmodel.MainViewModelFactory
import kotlinx.coroutines.*
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    
    private val STORAGE_PERMISSION_CODE = 100
    private var isDownloading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repository = MainRepository(RetrofitClient.apiService)
        viewModel = ViewModelProvider(this, MainViewModelFactory(repository))[MainViewModel::class.java]

        setupObservers()
        setupListeners()
        
        viewModel.fetchServerInfo()
        viewModel.checkUpdate()
    }

    private fun setupObservers() {
        viewModel.serverInfo.observe(this) { info ->
            binding.tvServerStatus.text = getString(R.string.server_status, info.status)
            binding.tvServerStatus.setTextColor(
                ContextCompat.getColor(this, if (info.status == "ONLINE") R.color.colorSuccess else R.color.colorError)
            )
            binding.tvPlayers.text = getString(R.string.players_online, info.playersOnline, info.maxPlayers)
            binding.tvPing.text = getString(R.string.ping, info.ping)
        }

        viewModel.clientVersion.observe(this) { version ->
            binding.tvClientVersion.text = "Client Version: ${version.version}"
            // Mocking current version as 1.0.0
            if (version.version != "1.0.0") {
                binding.btnUpdate.visibility = View.VISIBLE
            }
        }

        viewModel.error.observe(this) { errorMsg ->
            Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupListeners() {
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnPlay.setOnClickListener {
            checkAndPlay()
        }

        binding.btnUpdate.setOnClickListener {
            Toast.makeText(this, "Updating...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkAndPlay() {
        if (!hasStoragePermission()) {
            requestStoragePermission()
            return
        }

        val saDir = File(Environment.getExternalStorageDirectory(), "Android/data/com.rockstargames.gtasa")
        if (saDir.exists()) {
            launchGTA()
        } else {
            startDownloadClient()
        }
    }

    private fun startDownloadClient() {
        if (isDownloading) return
        isDownloading = true
        
        binding.layoutDownload.visibility = View.VISIBLE
        binding.btnPlay.isEnabled = false
        
        // Mocking download progress
        CoroutineScope(Dispatchers.Main).launch {
            for (i in 1..100) {
                delay(50) // Simulate download time
                binding.progressBar.progress = i
                binding.tvProgress.text = "$i%"
            }
            isDownloading = false
            binding.layoutDownload.visibility = View.GONE
            binding.btnPlay.isEnabled = true
            Toast.makeText(this@MainActivity, "Download Complete", Toast.LENGTH_SHORT).show()
            launchGTA()
        }
    }

    private fun launchGTA() {
        Toast.makeText(this, "Launching GTA SA:MP...", Toast.LENGTH_SHORT).show()
        val launchIntent = packageManager.getLaunchIntentForPackage("com.rockstargames.gtasa")
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            Toast.makeText(this, "GTA SA not installed correctly", Toast.LENGTH_LONG).show()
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
