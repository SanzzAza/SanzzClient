package com.sanzz.client.repository

import com.sanzz.client.api.ApiService
import com.sanzz.client.model.ClientVersion
import com.sanzz.client.model.ServerInfo
import kotlinx.coroutines.delay

class MainRepository(private val apiService: ApiService) {

    suspend fun getServerInfo(): Result<ServerInfo> {
        return try {
            // Uncomment to use real API
            // val response = apiService.getServerInfo()
            // if (response.isSuccessful) {
            //     Result.success(response.body()!!)
            // } else {
            //     Result.failure(Exception("Error fetching data"))
            // }
            
            // Mocking the response
            delay(1000)
            Result.success(ServerInfo("ONLINE", 150, 500, 45))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getClientVersion(): Result<ClientVersion> {
        return try {
            // Mocking the response
            delay(500)
            Result.success(ClientVersion("1.0.0", "https://example.com/client.apk", false))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
