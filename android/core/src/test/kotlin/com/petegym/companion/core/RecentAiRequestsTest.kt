package com.petegym.companion.core

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class RecentAiRequestsTest {
    private val now = 2 * RecentAiRequests.retentionMillis
    private fun entry(id:String,age:Long,text:String="Cable leg workout") = RecentAiRequest(id,"pump","Pump",text,now-age)
    @Test fun exactTwentyFourHourExpiryAndFutureEntriesAreExcluded() {
        val all=listOf(entry("expired",RecentAiRequests.retentionMillis),entry("recent",RecentAiRequests.retentionMillis-1),entry("future",-1))
        assertEquals(listOf("recent"),RecentAiRequests.current(all,now).map { it.id })
        assertTrue(RecentAiRequests.current(all,now+1).none { it.id=="recent" })
    }
    @Test fun recallSurvivesSerializationAndKeepsSeparateRepeatRequestsNewestFirst() {
        val all=listOf(entry("first",10),entry("second",0))
        val reloaded=Json.decodeFromString<List<RecentAiRequest>>(Json.encodeToString(all))
        assertEquals(listOf("second","first"),RecentAiRequests.current(reloaded,now).map { it.id })
        assertEquals(all.first().text,reloaded.first().text)
    }
    @Test fun historyIsBoundedAndRejectsMalformedEntries() {
        val all=(0..120).map { entry(it.toString(),it.toLong()) }+entry("bad",0," ")+entry("huge",0,"x".repeat(4001))
        val kept=RecentAiRequests.current(all,now)
        assertEquals(100,kept.size);assertEquals("0",kept.first().id);assertEquals("99",kept.last().id)
    }
}
