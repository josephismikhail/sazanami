package io.github.rsgarrido.sazanami.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QueueEntryOrderTest {
    @Test
    fun rememberedThenBaseThenTimelineKeepsOccurrencesAndSkipsStaleEntries() {
        val timeline = listOf("third", "dup-2", "last", "dup-1", "new")
        assertEquals(
            listOf("dup-1", "dup-2", "new", "third", "last"),
            orderedLiveEntryIds(timeline, listOf("gone", "dup-1", "dup-2"), listOf("new", "dup-1")) { it }
        )
    }

    @Test
    fun trackMatchesConsumeOccurrencesOnceAndKeepUnmatchedEntriesInTimelineOrder() {
        val entries = listOf("a-1" to "a", "c-1" to "c", "b-1" to "b", "a-2" to "a", "d-1" to "d")
        val keys = listOf("b", "absent", "a", "a", "a")
        fun order(strict: Boolean) = queueEntryIdsInTrackOrder(entries, keys, strict, { it.first }, { it.second })
        assertNull(order(true))
        assertEquals(listOf("b-1", "a-1", "a-2", "c-1", "d-1"), order(false))
    }

    @Test
    fun reversedLibrarySizeQueueMatchesAndPreservesEveryOccurrence() {
        val entries = List(10_000) { "entry-$it" }
        val reversed = entries.reversed()
        var trackKeyReads = 0
        val ordered = queueEntryIdsInTrackOrder(entries, reversed, true, { it }) {
            trackKeyReads++
            it
        }
        assertEquals(reversed, ordered)
        assertEquals(true, trackKeyReads <= entries.size + 1)
        assertEquals(reversed, orderedLiveEntryIds(entries, reversed, entries) { it })
    }
}
