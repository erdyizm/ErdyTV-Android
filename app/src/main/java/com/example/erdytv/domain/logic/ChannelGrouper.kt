package com.example.erdytv.domain.logic

import com.example.erdytv.data.model.Channel
import com.example.erdytv.domain.model.ChannelItem
import java.util.regex.Pattern

object ChannelGrouper {

    fun groupChannels(channels: List<Channel>): List<ChannelItem> {
        if (channels.size < 3) {
            return channels.map { ChannelItem.ChannelModel(it) }
        }

        val items = mutableListOf<ChannelItem>()
        val sortedChannels = channels.sortedBy { it.name }

        // Regex patterns to identify series
        // 1. "Name S01E01" -> Group: "Name"
        // 2. "Name E01" -> Group: "Name"
        val seriesPatterns = listOf(
            Pattern.compile("^(.*?)\\s+S(\\d+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("^(.*?)\\s+E(\\d+)", Pattern.CASE_INSENSITIVE)
        )

        var i = 0
        while (i < sortedChannels.size) {
            val current = sortedChannels[i]
            var seriesName: String? = null

            // Try to match a series pattern
            for (pattern in seriesPatterns) {
                val matcher = pattern.matcher(current.name)
                if (matcher.find()) {
                    seriesName = matcher.group(1)?.trim()
                    break
                }
            }

            // Fallback: Common Prefix Logic
            if (seriesName == null && i + 1 < sortedChannels.size) {
                val next = sortedChannels[i + 1]
                val prefix = commonPrefix(current.name, next.name)
                if (prefix != null && prefix.length > 5) {
                    seriesName = prefix.trim().trim { it == '-' || it == '_' || it == ':' || it == '|' }
                }
            }

            if (seriesName != null) {
                val groupChannels = mutableListOf<Channel>()
                groupChannels.add(current)
                
                var j = i + 1
                while (j < sortedChannels.size) {
                    val next = sortedChannels[j]
                    if (next.name.startsWith(seriesName)) {
                        groupChannels.add(next)
                        j++
                    } else {
                        break
                    }
                }

                if (groupChannels.size >= 3) {
                    // We found a series group. Now check for seasons within this group.
                    val groupItems = groupSeasons(groupChannels, seriesName)
                    items.add(ChannelItem.GroupModel(id = "group_$seriesName", name = seriesName, items = groupItems))
                    i = j
                    continue
                }
            }

            items.add(ChannelItem.ChannelModel(current))
            i++
        }

        return items
    }

    private fun groupSeasons(channels: List<Channel>, seriesName: String): List<ChannelItem> {
        // Regex to extract season number: "S01" or "Season 1"
        val seasonPattern = Pattern.compile("S(\\d+)|Season\\s*(\\d+)", Pattern.CASE_INSENSITIVE)

        val seasonMap = mutableMapOf<String, MutableList<Channel>>()
        val otherChannels = mutableListOf<Channel>()

        for (channel in channels) {
            val matcher = seasonPattern.matcher(channel.name)
            if (matcher.find()) {
                var seasonNum: String? = matcher.group(1)
                if (seasonNum == null) {
                    seasonNum = matcher.group(2)
                }

                if (seasonNum != null) {
                    // Normalize "01" to "1"
                    val num = seasonNum.toIntOrNull() ?: 0
                    val key = "Season $num"
                    seasonMap.getOrPut(key) { mutableListOf() }.add(channel)
                    continue
                }
            }
            otherChannels.add(channel)
        }

        val items = mutableListOf<ChannelItem>()

        // Add Season groups
        val sortedSeasons = seasonMap.keys.sortedBy {
            it.substringAfterLast(" ").toIntOrNull() ?: 0
        }

        for (season in sortedSeasons) {
            val seasonChannels = seasonMap[season]!!
            val seasonId = "group_${seriesName}_$season"
            items.add(ChannelItem.GroupModel(id = seasonId, name = season, items = seasonChannels.map { ChannelItem.ChannelModel(it) }))
        }

        // Add remaining channels
        items.addAll(otherChannels.map { ChannelItem.ChannelModel(it) })

        return items
    }

    private fun commonPrefix(str1: String, str2: String): String? {
        val minLength = minOf(str1.length, str2.length)
        var i = 0
        while (i < minLength && str1[i] == str2[i]) {
            i++
        }
        
        var prefix = str1.substring(0, i)
        
        // Remove trailing numbers if any, to avoid splitting "Show 1" and "Show 2" into "Show "
        // But we want to keep the name if it's "Show Name"
        // The swift logic was: remove trailing numbers.
        if (prefix.isNotEmpty() && prefix.last().isDigit()) {
             while (prefix.isNotEmpty() && prefix.last().isDigit()) {
                 prefix = prefix.dropLast(1)
             }
        }

        return if (prefix.isEmpty()) null else prefix
    }
}
