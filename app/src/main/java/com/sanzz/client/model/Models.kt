package com.sanzz.client.model

data class ServerInfo(
    val status: String,
    val playersOnline: Int,
    val maxPlayers: Int,
    val ping: Int
)

data class ClientVersion(
    val version: String,
    val downloadUrl: String,
    val isMandatory: Boolean
)
