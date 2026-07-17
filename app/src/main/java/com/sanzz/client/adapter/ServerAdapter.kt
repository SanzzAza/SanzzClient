package com.sanzz.client.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sanzz.client.databinding.ItemServerBinding
import com.sanzz.client.model.SampServer

class ServerAdapter(
    private var servers: List<SampServer>,
    private val onPlayClick: (SampServer) -> Unit
) : RecyclerView.Adapter<ServerAdapter.ServerViewHolder>() {

    inner class ServerViewHolder(val binding: ItemServerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServerViewHolder {
        val binding = ItemServerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ServerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ServerViewHolder, position: Int) {
        val server = servers[position]
        holder.binding.tvServerName.text = server.name
        holder.binding.tvServerIp.text = "${server.ip}:${server.port}"

        holder.binding.btnPlayServer.setOnClickListener {
            onPlayClick(server)
        }
    }

    override fun getItemCount() = servers.size

    fun updateData(newServers: List<SampServer>) {
        servers = newServers
        notifyDataSetChanged()
    }
}
