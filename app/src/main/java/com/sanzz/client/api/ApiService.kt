package com.sanzz.client.api

import com.sanzz.client.model.ClientVersion
import com.sanzz.client.model.ServerInfo
import retrofit2.Response
import retrofit2.http.GET

interface ApiService {
    @GET("server/info")
    suspend fun getServerInfo(): Response<ServerInfo>

    @GET("client/version")
    suspend fun getClientVersion(): Response<ClientVersion>
}
