package com.example.erdytv.data.parser

import com.example.erdytv.data.model.Category
import com.example.erdytv.data.model.Channel
import java.util.regex.Pattern

object M3UParser {
    fun parse(content: String, onProgress: (Int, Int) -> Unit = { _, _ -> }): List<Category> {
        val categories = mutableMapOf<String, MutableList<Channel>>()
        var currentGroup = "Uncategorized"
        var currentLogo: String? = null
        var currentName: String? = null
        
        val lines = content.lines()
        val totalLines = lines.size
        
        for ((index, line) in lines.withIndex()) {
            // Report progress every 100 lines or so to avoid spamming
            if (index % 100 == 0) {
                onProgress(index, totalLines)
            }

            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            
            if (trimmed.startsWith("#EXTINF")) {
                // Parse metadata
                // Example: #EXTINF:-1 tvg-logo="http://..." group-title="News",Channel Name
                
                // Extract group-title
                val groupMatch = Pattern.compile("group-title=\"([^\"]*)\"").matcher(trimmed)
                if (groupMatch.find()) {
                    currentGroup = groupMatch.group(1) ?: "Uncategorized"
                } else {
                    currentGroup = "Uncategorized"
                }
                
                // Extract logo
                val logoMatch = Pattern.compile("tvg-logo=\"([^\"]*)\"").matcher(trimmed)
                if (logoMatch.find()) {
                    currentLogo = logoMatch.group(1)
                } else {
                    currentLogo = null
                }
                
                // Extract name (after the last comma)
                val lastCommaIndex = trimmed.lastIndexOf(',')
                if (lastCommaIndex != -1) {
                    currentName = trimmed.substring(lastCommaIndex + 1).trim()
                } else {
                    currentName = "Unknown Channel"
                }
                
            } else if (!trimmed.startsWith("#")) {
                // This should be the URL
                if (currentName != null) {
                    val isLive = calculateIsLive(trimmed, currentName!!)
                    val channel = Channel(
                        name = currentName!!,
                        logoURL = currentLogo,
                        streamURL = trimmed,
                        group = currentGroup,
                        isLive = isLive
                    )
                    
                    categories.getOrPut(currentGroup) { mutableListOf() }.add(channel)
                }
                
                // Reset for next entry
                currentName = null
                currentLogo = null
                currentGroup = "Uncategorized"
            }
        }
        
        onProgress(totalLines, totalLines)
        
        return categories.map { Category(name = it.key, channels = it.value) }
            .sortedBy { it.name }
    }
    
    private fun calculateIsLive(url: String, name: String): Boolean {
        // Check for common video extensions
        val lowerUrl = url.lowercase()
        val videoExtensions = listOf(".mp4", ".mkv", ".avi", ".mov", ".flv", ".wmv")
        if (videoExtensions.any { lowerUrl.endsWith(it) }) {
            return false
        }
        
        // Check for Series/Episode patterns in the name
        // e.g. "S01E01", "E01", "Season 1"
        val patterns = listOf(
            Pattern.compile("S\\d+E\\d+"),      // S01E01
            Pattern.compile("\\sE\\d+"),        // E01
            Pattern.compile("Season\\s*\\d+")   // Season 1
        )
        
        for (pattern in patterns) {
            if (pattern.matcher(name).find()) {
                return false
            }
        }
        
        return true
    }
}
