package com.sanzz.client.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanzz.client.model.ClientVersion
import com.sanzz.client.model.ServerInfo
import com.sanzz.client.repository.MainRepository
import kotlinx.coroutines.launch

class MainViewModel(private val repository: MainRepository) : ViewModel() {

    private val _serverInfo = MutableLiveData<ServerInfo>()
    val serverInfo: LiveData<ServerInfo> = _serverInfo

    private val _clientVersion = MutableLiveData<ClientVersion>()
    val clientVersion: LiveData<ClientVersion> = _clientVersion

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun fetchServerInfo() {
        viewModelScope.launch {
            repository.getServerInfo().fold(
                onSuccess = { _serverInfo.value = it },
                onFailure = { _error.value = it.message }
            )
        }
    }

    fun checkUpdate() {
        viewModelScope.launch {
            repository.getClientVersion().fold(
                onSuccess = { _clientVersion.value = it },
                onFailure = { _error.value = it.message }
            )
        }
    }
}
