package com.petegym.companion.core

import kotlinx.serialization.Serializable

@Serializable
data class RecentAiRequest(val id: String, val gymId: String, val gymName: String, val text: String, val createdAt: Long)

/** Prompt recall only: never includes replies, credentials or training mutations. */
object RecentAiRequests {
    const val retentionMillis = 24 * 60 * 60 * 1000L
    const val maximumEntries = 100
    fun current(entries: List<RecentAiRequest>, now: Long): List<RecentAiRequest> = entries
        .filter { it.createdAt <= now && it.createdAt > now - retentionMillis && it.id.isNotBlank() && it.gymId.isNotBlank() && it.text.isNotBlank() && it.text.length <= 4000 }
        .distinctBy { it.id }.sortedByDescending { it.createdAt }.take(maximumEntries)
}
