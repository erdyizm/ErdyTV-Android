package com.example.erdytv.domain.model

import com.example.erdytv.data.model.Channel

sealed class ChannelItem {
    data class ChannelModel(val channel: Channel) : ChannelItem()
    data class GroupModel(val id: String, val name: String, val items: List<ChannelItem>) : ChannelItem()
}
