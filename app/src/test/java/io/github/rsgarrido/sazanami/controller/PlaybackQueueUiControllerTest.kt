package io.github.rsgarrido.sazanami.controller

import android.net.Uri
import io.github.rsgarrido.sazanami.R
import io.github.rsgarrido.sazanami.data.Song
import io.github.rsgarrido.sazanami.data.membershipKey
import io.github.rsgarrido.sazanami.data.local.PersistedQueueRepeatMode
import io.github.rsgarrido.sazanami.data.local.PlaybackQueueEntity
import io.github.rsgarrido.sazanami.data.local.PlaybackQueueEntryEntity
import io.github.rsgarrido.sazanami.player.PlaybackQueueEntryRemoval
import io.github.rsgarrido.sazanami.ui.state.PlaybackUiState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class PlaybackQueueUiControllerTest {
    @Test
    fun ownershipPublicationRefreshesRestoredOrUnassignedQueueWithoutQueueRowChanges() = runBlocking {
        val androidSong=song(1L)
        val directSong=song(2L)
        val operations=FakeOperations(activeQueueId="B").apply {
            add(queue("A","Android","a",androidSong))
            add(queue("B","Direct","b",directSong))
        }
        val revisions=MutableStateFlow(0L)
        val staleDirect=MutableStateFlow<LiveActiveQueueForUi?>(LiveActiveQueueForUi(
            songs=listOf(directSong),entryIds=listOf("b"),currentEntryId="b",queueId="B"))
        val scope=CoroutineScope(SupervisorJob()+Dispatchers.Unconfined)
        val controller=PlaybackQueueUiController(object : PlaybackQueueUiOperations by operations {
            override fun observeQueues()=observeQueueOwnershipChanges(operations.observeQueues(),revisions)
            override fun observeLiveActiveQueue()=staleDirect
        },scope)
        try {
            withTimeout(5000) { controller.state.first { !it.isLoading && it.activeQueueId=="B" } }
            assertEquals("B",controller.state.value.activeQueueId)
            operations.activeQueueId="A";revisions.value++
            withTimeout(5000) { controller.state.first { it.activeQueueId=="A" } }
            assertEquals("A",controller.state.value.activeQueueId)
            assertEquals(androidSong,controller.state.value.queues.single { it.isActive }.currentTrack)
            assertEquals(listOf("a"),controller.state.value.activeEntries.map { it.entryId })
            operations.activeQueueId=null;revisions.value++
            withTimeout(5000) { controller.state.first { it.activeQueueId==null } }
            assertNull(controller.state.value.activeQueueId)
            assertFalse(controller.state.value.queues.any { it.isActive })
            staleDirect.value=staleDirect.value!!.copy(currentEntryId="obsolete-direct-entry")
            assertNull(controller.state.value.activeQueueId)
            assertTrue(controller.state.value.activeEntries.isEmpty())
        } finally { scope.cancel() }
    }

    @Test
    fun queueListMapsActiveCurrentAndSelectedStateIndependently() {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "Morning", "a", song(1L)))
            add(queue("B", "Evening", "b", song(2L)))
        }
        val controller = controller(operations)

        assertEquals("A", controller.state.value.activeQueueId)
        assertEquals("A", controller.state.value.selectedQueueId)
        assertTrue(controller.state.value.queues.first { it.queueId == "A" }.isActive)
        assertEquals(
            R.string.queue_state_playing,
            controller.state.value.queues.first { it.queueId == "A" }.stateLabelRes
        )
        assertEquals(1, controller.state.value.queues.first { it.queueId == "A" }.currentPosition)
        assertEquals("Song 1", controller.state.value.queues.first { it.queueId == "A" }.currentTrack?.title)

        controller.selectQueue("B")

        assertEquals("A", controller.state.value.activeQueueId)
        assertEquals("B", controller.state.value.selectedQueueId)
        assertFalse(controller.state.value.selectedQueue?.isActive == true)
        assertEquals(R.string.queue_state_viewing, controller.state.value.selectedQueue?.stateLabelRes)
        assertEquals(0, operations.switchCount)
    }

    @Test
    fun staleLiveSnapshotCannotSupplyAnotherQueueCardsRepresentativeTrack() {
        val firstQueueSong = song(1L)
        val secondQueueSong = song(2L)
        val first = queue("A", "First", "a", firstQueueSong)
        val second = queue("B", "Second", "b", secondQueueSong)

        val state = buildState(
            loadedQueues = listOf(first, second),
            activeQueueId = "B",
            selectedQueueId = "B",
            liveActiveQueue = LiveActiveQueueForUi(
                songs = listOf(firstQueueSong),
                entryIds = listOf("a"),
                currentEntryId = "a",
                queueId = "A"
            )
        )

        val activeCard = state.queues.first { queue -> queue.queueId == "B" }
        assertEquals(secondQueueSong, activeCard.currentTrack)
        assertEquals(secondQueueSong, activeCard.representativeTrack)
        assertEquals(listOf("b"), state.selectedEntries.map { entry -> entry.entryId })
    }

    @Test
    fun timelineHandoffCannotReplaceActiveCardArtworkWhileQueueSwitchIsInProgress() {
        val persistedActiveSong = song(1L)
        val incomingQueueSong = song(2L)
        val active = queue("A", "First", "a", persistedActiveSong)

        val state = buildState(
            loadedQueues = listOf(active),
            activeQueueId = "A",
            selectedQueueId = "A",
            liveActiveQueue = LiveActiveQueueForUi(
                songs = listOf(incomingQueueSong),
                entryIds = listOf("incoming"),
                currentEntryId = "incoming",
                queueId = "A"
            ),
            previous = PlaybackQueueHubUiState(isSwitching = true)
        )

        val activeCard = state.queues.single()
        assertEquals(persistedActiveSong, activeCard.currentTrack)
        assertEquals(persistedActiveSong, activeCard.representativeTrack)
        assertEquals(listOf("a"), state.selectedEntries.map { entry -> entry.entryId })
    }

    @Test
    fun structuralLiveQueueMutationRefreshesTheActiveQueueWithoutARoomEmission() {
        val first = song(1L)
        val added = song(2L)
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queueWithEntries("A", "A", "a", listOf("a" to first, "added" to added)))
            publishLive(first)
        }
        val controller = controller(operations)

        operations.publishLive(first, added)

        assertEquals(2, controller.state.value.selectedQueueEntryCount)
        assertEquals(
            listOf("Song 1", "Song 2"),
            controller.state.value.selectedEntries.mapNotNull { entry -> entry.song?.title }
        )
        assertTrue(controller.state.value.selectedEntries.first().isCurrent)
    }

    @Test
    fun timelineRevisionRepublishesAppendedEntryIdsWithoutAMediaTransition() = runBlocking {
        val first = song(1L)
        val added = song(2L)
        val playbackStates = MutableStateFlow(
            PlaybackUiState(
                isConnected = true,
                currentSong = first,
                queuedSongs = listOf(added)
            )
        )
        val timelineRevisions = MutableStateFlow(0L)
        var entryIds = listOf("first")
        val emissions = Channel<LiveActiveQueueForUi?>(Channel.UNLIMITED)
        val collection = launch(start = CoroutineStart.UNDISPATCHED) {
            observeLiveActiveQueueForUi(
                playbackStates = playbackStates,
                timelineRevisions = timelineRevisions,
                activeQueueEntryIds = { entryIds },
                activeQueueCurrentEntryId = { "first" },
                activeQueueId = { "A" }
            ).collect { emission -> emissions.send(emission) }
        }
        val initial = emissions.receive()

        entryIds = listOf("first", "added")
        timelineRevisions.value = 1L
        val revised = emissions.receive()
        collection.cancelAndJoin()
        emissions.close()

        assertEquals(listOf("first"), initial?.entryIds)
        assertEquals(listOf("first", "added"), revised?.entryIds)
        assertEquals(listOf(1L, 2L), revised?.songs?.map(Song::id))
        assertEquals("A", revised?.queueId)
        assertEquals(first, playbackStates.value.currentSong)
    }

    @Test
    fun timelineRevisionPublishesAFullBatchAppendInSuppliedOrder() = runBlocking {
        val first = song(1L)
        val appended = (2L..15L).map(::song)
        val playbackStates = MutableStateFlow(
            PlaybackUiState(
                isConnected = true,
                currentSong = first,
                queuedSongs = appended
            )
        )
        val timelineRevisions = MutableStateFlow(0L)
        var entryIds = listOf("entry-1")
        val emissions = Channel<LiveActiveQueueForUi?>(Channel.UNLIMITED)
        val collection = launch(start = CoroutineStart.UNDISPATCHED) {
            observeLiveActiveQueueForUi(
                playbackStates = playbackStates,
                timelineRevisions = timelineRevisions,
                activeQueueEntryIds = { entryIds },
                activeQueueCurrentEntryId = { "entry-1" }
            ).collect { emission -> emissions.send(emission) }
        }
        emissions.receive()

        entryIds = (1L..15L).map { id -> "entry-$id" }
        timelineRevisions.value = 1L
        val revised = emissions.receive()
        collection.cancelAndJoin()
        emissions.close()

        assertEquals(
            (1L..15L).map { id -> "entry-$id" },
            revised?.entryIds
        )
        assertEquals((1L..15L).toList(), revised?.songs?.map(Song::id))
        assertEquals("entry-1", revised?.currentEntryId)
    }

    @Test
    fun liveProjectionRejectsRuntimeEntryIdsMissingFromAuthoritativePersistence() {
        val persisted = queueWithEntries(
            id = "A",
            name = "A",
            currentEntry = "first",
            entries = listOf("first" to song(1L), "survivor" to song(2L))
        )

        val state = buildState(
            loadedQueues = listOf(persisted),
            activeQueueId = "A",
            selectedQueueId = "A",
            liveActiveQueue = LiveActiveQueueForUi(
                songs = listOf(song(1L), song(2L), song(3L)),
                entryIds = listOf("first", "survivor", "removed-ghost"),
                currentEntryId = "first",
                queueId = "A"
            )
        )

        assertEquals(listOf("first", "survivor"), state.selectedEntries.map { it.entryId })
        assertEquals(2, state.selectedQueueEntryCount)
    }

    @Test
    fun authoritativeActiveEntriesKeepUpdatingWhileInspectingInactiveQueue() {
        val active = song(1L)
        val added = song(2L)
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queueWithEntries("A", "A", "a", listOf("a" to active, "added" to added)))
            add(queue("B", "B", "b", song(3L)))
            publishLiveWithIds(listOf("a"), active)
        }
        val controller = controller(operations)
        controller.selectQueue("B")

        operations.publishLiveWithIds(listOf("a", "added"), active, added)

        assertEquals("B", controller.state.value.selectedQueueId)
        assertEquals(listOf("a", "added"), controller.state.value.activeEntries.map { it.entryId })
        assertEquals(listOf("b"), controller.state.value.selectedEntries.map { it.entryId })
    }

    @Test
    fun activeCurrentAndUpNextStartAtStableLiveCurrentWhilePersistenceStaysComplete() {
        val songs = (1L..4L).map(::song)
        val loaded = queueWithEntries(
            id = "A",
            name = "A",
            currentEntry = "A",
            entries = listOf("A", "B", "C", "D").zip(songs)
        )
        val state = buildState(
            loadedQueues = listOf(loaded),
            activeQueueId = "A",
            selectedQueueId = "A",
            liveActiveQueue = LiveActiveQueueForUi(
                songs = songs.drop(2),
                entryIds = listOf("A", "B", "C", "D"),
                currentEntryId = "C",
                queueId = "A"
            )
        )

        assertEquals(listOf("C", "D"), state.selectedEntries.map { it.entryId })
        assertTrue(state.selectedEntries.first().isCurrent)
        assertEquals(listOf("C", "D"), state.activeEntries.map { it.entryId })
        assertEquals(listOf("A", "B", "C", "D"), loaded.entries.map { it.entry.entryId })
        assertEquals(4, state.selectedQueue?.entryCount)
        assertEquals(3, state.selectedQueue?.currentPosition)
    }

    @Test
    fun fallbackMatchesDuplicateOccurrencesInSavedOrderAndSkipsUnresolvedEntries() {
        val duplicate = song(1L)
        val other = song(2L)
        val persisted = queueWithEntries(
            "A", "A", "first",
            listOf("unresolved" to duplicate, "first" to duplicate, "other" to other, "second" to duplicate)
        ).entries.map { item ->
            if (item.entry.entryId == "unresolved") item.copy(song = null) else item
        }
        val live = listOf(other, duplicate, duplicate, duplicate)

        val entries = buildLiveActiveQueueEntries(
            persistedEntries = persisted,
            liveSongs = live,
            liveEntryIds = listOf("unknown"),
            liveCurrentEntryId = "unknown"
        )

        assertEquals(listOf("other", "first", "second", "live:3:${duplicate.membershipKey()}"), entries.map { it.entryId })
        assertEquals(live, entries.map { it.song })
        assertEquals(listOf(true, false, false, false), entries.map { it.isCurrent })
    }

    @Test
    fun liveOnlyActiveProjectionAlignsSongsAfterTheHiddenTimelinePrefix() {
        val current = song(3L)
        val next = song(4L)

        val entries = buildLiveActiveQueueEntries(
            persistedEntries = emptyList(),
            liveSongs = listOf(current, next),
            liveEntryIds = listOf("A", "B", "C", "D"),
            liveCurrentEntryId = "C"
        )

        assertEquals(listOf("C", "D"), entries.map { it.entryId })
        assertEquals(listOf(current, next), entries.map { it.song })
        assertTrue(entries.first().isCurrent)
    }

    @Test
    fun activePersistedFallbackHidesPlayedPrefixAndKeepsFullCardPosition() {
        val songs = (1L..5L).map(::song)
        val loaded = queueWithEntries(
            id = "A",
            name = "A",
            currentEntry = "C",
            entries = listOf("A", "B", "C", "D", "E").zip(songs)
        ).let { queue ->
            queue.copy(queue = queue.queue.copy(shuffleEnabled = true))
        }

        val state = buildState(
            loadedQueues = listOf(loaded),
            activeQueueId = "A",
            selectedQueueId = "A",
            liveActiveQueue = null
        )

        assertEquals(listOf("C", "D", "E"), state.selectedEntries.map { it.entryId })
        assertEquals(listOf("C", "D", "E"), state.activeEntries.map { it.entryId })
        assertTrue(state.selectedEntries.first().isCurrent)
        assertEquals(5, state.selectedQueue?.entryCount)
        assertEquals(3, state.selectedQueue?.currentPosition)
        assertTrue(state.selectedQueue?.shuffleEnabled == true)
    }

    @Test
    fun switchingAwayMakesFormerActiveQueueShowItsCompleteSavedOrderAgain() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queueWithEntries(
                id = "A",
                name = "A",
                currentEntry = "A3",
                entries = listOf("A1", "A2", "A3", "A4").zip((1L..4L).map(::song))
            ))
            add(queueWithEntries(
                id = "B",
                name = "B",
                currentEntry = "B2",
                entries = listOf("B1", "B2", "B3").zip((5L..7L).map(::song))
            ))
        }
        val controller = controller(operations)

        assertEquals(listOf("A3", "A4"), controller.state.value.selectedEntries.map { it.entryId })
        controller.selectQueue("B")
        assertEquals(listOf("B1", "B2", "B3"), controller.state.value.selectedEntries.map { it.entryId })

        controller.switchSelectedQueue().join()
        assertEquals(listOf("B2", "B3"), controller.state.value.selectedEntries.map { it.entryId })

        controller.selectQueue("A")
        assertEquals(
            listOf("A1", "A2", "A3", "A4"),
            controller.state.value.selectedEntries.map { it.entryId }
        )
    }

    @Test
    fun activeProjectedReorderUsesFullPersistedCurrentOffsetAndStableDuplicateEntryId() =
        runBlocking {
            val duplicate = song(7L)
            val operations = FakeOperations(activeQueueId = "A").apply {
                add(queueWithEntries(
                    id = "A",
                    name = "A",
                    currentEntry = "current",
                    entries = listOf(
                        "duplicate-1" to duplicate,
                        "before" to song(8L),
                        "current" to song(9L),
                        "next" to song(10L),
                        "duplicate-2" to duplicate
                    )
                ))
            }
            val controller = controller(operations)

            assertEquals(
                listOf("current", "next", "duplicate-2"),
                controller.state.value.selectedEntries.map { it.entryId }
            )
            controller.reorderEntry("A", "duplicate-2", 1).join()

            assertEquals(Triple("A", "duplicate-2", 3), operations.lastReorder)
        }

    @Test
    fun activeDuplicateInstancesRemainAddressedByStableEntryIdAfterJumping() = runBlocking {
        val duplicate = song(7L)
        val middle = song(8L)
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queueWithEntries(
                id = "A",
                name = "A",
                currentEntry = "duplicate-1",
                entries = listOf(
                    "duplicate-1" to duplicate,
                    "middle" to middle,
                    "duplicate-2" to duplicate
                )
            ))
            publishLiveTimeline(
                entryIds = listOf("duplicate-1", "middle", "duplicate-2"),
                currentEntryId = "middle",
                songs = arrayOf(middle, duplicate)
            )
        }
        val controller = controller(operations)

        assertEquals(
            listOf("middle", "duplicate-2"),
            controller.state.value.selectedEntries.map { it.entryId }
        )
        controller.playEntry("A", "duplicate-2").join()
        assertEquals("A" to "duplicate-2", operations.playedEntry)
    }

    @Test
    fun activeRemoveAndReorderUpdateHubImmediatelyWithoutRoomEmission() = runBlocking {
        val first = song(1L)
        val second = song(2L)
        val third = song(3L)
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queueWithEntries(
                "A",
                "A",
                "first",
                listOf("first" to first, "second" to second, "third" to third)
            ))
            publishLiveWithIds(listOf("first", "second", "third"), first, second, third)
        }
        val controller = controller(operations)

        controller.reorderEntry("A", "third", 1).join()
        assertEquals(
            listOf("first", "third", "second"),
            controller.state.value.selectedEntries.map { it.entryId }
        )

        controller.removeEntry("A", "second").join()
        assertEquals(listOf("first", "third"), controller.state.value.selectedEntries.map { it.entryId })
        assertEquals(1, operations.removeEntryCount)
        assertEquals(1, operations.reorderEntryCount)
        assertNull(controller.state.value.message)
    }

    @Test
    fun successfulInactiveRemovalDoesNotPublishFailure() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "A", "a", song(1L)))
            add(queue("B", "B", "b", song(2L)))
        }
        val controller = controller(operations)
        controller.selectQueue("B")

        controller.removeEntry("B", "b").join()

        assertEquals(1, operations.removeEntryCount)
        assertNull(controller.state.value.message)
        assertTrue(controller.state.value.removalUndoEventId != null)
    }

    @Test
    fun genuineRemovalFailureKeepsEntryAndResetsCommittedSwipeState() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "A", "a", song(1L)))
            removeSucceeds = false
        }
        val controller = controller(operations)
        val resetBefore = controller.state.value.swipeResetVersions["a"] ?: 0L

        controller.removeEntry("A", "a").join()

        assertEquals(listOf("a"), controller.state.value.selectedEntries.map { it.entryId })
        assertEquals(R.string.queue_message_remove_failed, controller.state.value.message)
        assertTrue(requireNotNull(controller.state.value.swipeResetVersions["a"]) > resetBefore)
        assertEquals(setOf("a"), controller.state.value.swipeResetVersions.keys)
    }

    @Test
    fun removalUndoEventIsOneShotAndClearsPendingRemovalOnDismissal() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "A", "a", song(1L)))
        }
        val controller = controller(operations)

        controller.removeEntry("A", "a").join()
        val eventId = requireNotNull(controller.state.value.removalUndoEventId)
        controller.clearRemovalUndo()

        assertNull(controller.state.value.removalUndoEventId)
        controller.undoLastRemoval().join()
        assertEquals(0, operations.undoCount)

        controller.removeEntry("A", "a").join()
        assertTrue(requireNotNull(controller.state.value.removalUndoEventId) > eventId)
    }

    @Test
    fun undoRestoresTheExactStableEntryAndOriginalPlaybackPosition() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queueWithEntries(
                id = "A",
                name = "A",
                currentEntry = "a",
                entries = listOf("a" to song(1L), "unrelated" to song(2L))
            ))
        }
        val controller = controller(operations)

        controller.removeEntry("A", "a").join()
        controller.undoLastRemoval().join()

        assertEquals(1, operations.undoCount)
        assertEquals("a", operations.lastUndo?.entry?.entryId)
        assertEquals("first", operations.lastUndo?.originalCurrentEntryId)
        assertEquals(400L, operations.lastUndo?.originalCurrentPositionMs)
        assertNull(controller.state.value.removalUndoEventId)
        assertTrue(controller.state.value.swipeResetVersions.containsKey("a"))
        assertFalse(controller.state.value.swipeResetVersions.containsKey("unrelated"))
        assertEquals(
            listOf("a", "unrelated"),
            controller.state.value.selectedEntries.map { it.entryId }
        )
    }

    @Test
    fun duplicateRemovalCallbackWhileCommandIsInFlightIsIgnored() = runBlocking {
        val gate = CompletableDeferred<Unit>()
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "A", "a", song(1L)))
            removeGate = gate
        }
        val controller = controller(operations)

        val first = controller.removeEntry("A", "a")
        val duplicate = controller.removeEntry("A", "a")
        assertEquals(1, operations.removeEntryCount)

        gate.complete(Unit)
        first.join()
        duplicate.join()
        assertEquals(1, operations.removeEntryCount)
        assertNull(controller.state.value.message)
    }

    @Test
    fun explicitResumeSwitchesExactlyOnceAndSelectionAloneNeverSwitches() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "A", "a", song(1L)))
            add(queue("B", "B", "b", song(2L)))
        }
        val controller = controller(operations)
        controller.selectQueue("B")
        assertEquals(0, operations.switchCount)

        controller.switchSelectedQueue().join()

        assertEquals(1, operations.switchCount)
        assertEquals("B", operations.activeQueueId)
        assertTrue(controller.state.value.selectedQueue?.isActive == true)
    }

    @Test
    fun failedSwitchKeepsTheActiveQueueAndSurfacesLightweightFeedback() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "A", "a", song(1L)))
            add(queue("B", "B", "b", song(2L)))
            switchResult = false
        }
        val controller = controller(operations)
        controller.selectQueue("B")

        controller.switchSelectedQueue().join()

        assertEquals(1, operations.switchCount)
        assertEquals("A", controller.state.value.activeQueueId)
        assertEquals("B", controller.state.value.selectedQueueId)
        assertEquals(
            R.string.queue_message_switch_failed,
            controller.state.value.message
        )
    }

    @Test
    fun createSelectsNewIndependentInactiveQueue() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "Queue 1", "a", song(1L)))
            createResult = queue("B", "Queue 2", "b", song(1L))
        }
        val controller = controller(operations)

        controller.createQueueFromCurrent().join()

        assertEquals(1, operations.createCount)
        assertEquals("A", controller.state.value.activeQueueId)
        assertEquals("B", controller.state.value.selectedQueueId)
        assertFalse(controller.state.value.selectedQueue?.isActive == true)
    }

    @Test
    fun createInactiveQueueReportsSuccessWithoutChangingActiveOrViewedQueue() = runBlocking {
        val selectedSongs = listOf(song(3L), song(2L), song(3L))
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "Queue 1", "a", song(1L)))
            createInactiveResult = queue("B", "Queue 2", "b", song(3L))
        }
        val controller = controller(operations)
        val completions = mutableListOf<String?>()

        controller.createInactiveQueue(selectedSongs, completions::add).join()

        assertEquals(1, operations.createInactiveCount)
        assertEquals(listOf(3L, 2L, 3L), operations.createInactiveSongs.map(Song::id))
        assertEquals(listOf("B"), completions)
        assertEquals("A", controller.state.value.activeQueueId)
        assertEquals("A", controller.state.value.selectedQueueId)
        assertNull(controller.state.value.message)
    }

    @Test
    fun failedInactiveQueueCreationReportsFailureForSelectionRetention() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "Queue 1", "a", song(1L)))
        }
        val controller = controller(operations)
        val completions = mutableListOf<String?>()

        controller.createInactiveQueue(listOf(song(2L)), completions::add).join()

        assertEquals(listOf<String?>(null), completions)
        assertEquals("A", controller.state.value.activeQueueId)
        assertEquals("A", controller.state.value.selectedQueueId)
        assertEquals(R.string.queue_message_create_failed, controller.state.value.message)
    }

    @Test
    fun existingInactiveQueueAppendStillReportsCompletionNormally() = runBlocking {
        val selectedSongs = listOf(song(4L), song(5L))
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "Queue 1", "a", song(1L)))
            add(queue("B", "Road trip", "b", song(2L)))
        }
        val controller = controller(operations)
        val completions = mutableListOf<Boolean>()

        controller.addToInactiveQueue("B", selectedSongs, completions::add).join()

        assertEquals(1, operations.addInactiveCount)
        assertEquals("B", operations.addInactiveQueueId)
        assertEquals(listOf(4L, 5L), operations.addInactiveSongs.map(Song::id))
        assertEquals(listOf(true), completions)
        assertEquals("A", controller.state.value.activeQueueId)
        assertNull(controller.state.value.message)
    }

    @Test
    fun failedExistingQueueAppendReportsFailureForSelectionRetention() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "Queue 1", "a", song(1L)))
            add(queue("B", "Road trip", "b", song(2L)))
            addInactiveResult = false
        }
        val controller = controller(operations)
        val completions = mutableListOf<Boolean>()

        controller.addToInactiveQueue("B", listOf(song(4L)), completions::add).join()

        assertEquals(listOf(false), completions)
        assertEquals("A", controller.state.value.activeQueueId)
        assertEquals(
            R.string.queue_message_add_failed,
            controller.state.value.message
        )
    }

    @Test
    fun renameTrimsInputAndRejectsBlankNames() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "Queue 1", "a", song(1L)))
        }
        val controller = controller(operations)

        controller.renameQueue("A", "  Driving  ").join()
        assertEquals("Driving", operations.renamedName)
        controller.renameQueue("A", "   ").join()

        assertEquals(1, operations.renameCount)
        assertEquals(R.string.queue_message_name_blank, controller.state.value.message)
        assertEquals("Trimmed", validatedQueueName("  Trimmed "))
        assertNull(validatedQueueName("  "))
    }

    @Test
    fun deleteAllowsInactiveButProtectsActiveAndSoleQueue() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "A", "a", song(1L)))
            add(queue("B", "B", "b", song(2L)))
        }
        val controller = controller(operations)

        controller.deleteQueue("A").join()
        assertEquals(0, operations.deleteCount)
        assertEquals(R.string.queue_message_active_cannot_delete, controller.state.value.message)

        controller.deleteQueue("B").join()
        assertEquals(1, operations.deleteCount)
        assertEquals(listOf("A"), controller.state.value.queues.map { it.queueId })

        controller.deleteQueue("A").join()
        assertEquals(1, operations.deleteCount)
        assertEquals(R.string.queue_message_only_remaining, controller.state.value.message)
    }

    @Test
    fun selectionFallsBackToActiveQueueWhenSelectedQueueDisappears() = runBlocking {
        val operations = FakeOperations(activeQueueId = "A").apply {
            add(queue("A", "A", "a", song(1L)))
            add(queue("B", "B", "b", song(2L)))
        }
        val controller = controller(operations)
        controller.selectQueue("B")

        controller.deleteQueue("B").join()

        assertEquals("A", controller.state.value.selectedQueueId)
        assertEquals("A", controller.state.value.activeQueueId)
    }

    private fun controller(operations: FakeOperations) = PlaybackQueueUiController(
        operations = operations,
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    )

    private class FakeOperations(
        var activeQueueId: String?
    ) : PlaybackQueueUiOperations {
        private val queueFlow = MutableStateFlow<List<PlaybackQueueEntity>>(emptyList())
        private val liveQueueFlow = MutableStateFlow<LiveActiveQueueForUi?>(null)
        private val loaded = linkedMapOf<String, LoadedQueueForUi>()
        var switchCount = 0
        var createCount = 0
        var renameCount = 0
        var deleteCount = 0
        var renamedName: String? = null
        var createResult: LoadedQueueForUi? = null
        var createInactiveResult: LoadedQueueForUi? = null
        var createInactiveCount = 0
        var createInactiveSongs = emptyList<Song>()
        var addInactiveCount = 0
        var addInactiveQueueId: String? = null
        var addInactiveSongs = emptyList<Song>()
        var addInactiveResult = true
        var switchResult = true
        var removeEntryCount = 0
        var reorderEntryCount = 0
        var lastReorder: Triple<String, String, Int>? = null
        var playedEntry: Pair<String, String>? = null
        var removeSucceeds = true
        var removeGate: CompletableDeferred<Unit>? = null
        var undoCount = 0
        var lastUndo: PlaybackQueueEntryRemoval? = null

        fun add(queue: LoadedQueueForUi) {
            loaded[queue.queue.queueId] = queue
            publish()
        }

        fun publishLive(vararg songs: Song) {
            liveQueueFlow.value = LiveActiveQueueForUi(
                songs = songs.toList(),
                queueId = activeQueueId
            )
        }

        fun publishLiveWithIds(entryIds: List<String>, vararg songs: Song) {
            liveQueueFlow.value = LiveActiveQueueForUi(
                songs = songs.toList(),
                entryIds = entryIds,
                queueId = activeQueueId
            )
        }

        fun publishLiveTimeline(
            entryIds: List<String>,
            currentEntryId: String,
            vararg songs: Song
        ) {
            liveQueueFlow.value = LiveActiveQueueForUi(
                songs = songs.toList(),
                entryIds = entryIds,
                currentEntryId = currentEntryId,
                queueId = activeQueueId
            )
        }

        override fun observeQueues(): Flow<List<PlaybackQueueEntity>> = queueFlow

        override fun observeLiveActiveQueue(): Flow<LiveActiveQueueForUi?> = liveQueueFlow

        override suspend fun listQueues(): List<PlaybackQueueEntity> = queueFlow.value

        override suspend fun getActiveQueueId(): String? = activeQueueId

        override suspend fun loadQueue(queueId: String): LoadedQueueForUi? = loaded[queueId]

        override suspend fun switchQueue(queueId: String): Boolean {
            switchCount += 1
            if (!switchResult) return false
            activeQueueId = queueId
            publish()
            return true
        }

        override suspend fun createQueueFromCurrent(): String? {
            createCount += 1
            val created = createResult ?: return null
            add(created)
            return created.queue.queueId
        }

        override suspend fun createInactiveQueue(songs: List<Song>): String? {
            createInactiveCount += 1
            createInactiveSongs = songs
            val created = createInactiveResult ?: return null
            add(created)
            return created.queue.queueId
        }

        override suspend fun addToInactiveQueue(queueId: String, songs: List<Song>): Boolean {
            addInactiveCount += 1
            addInactiveQueueId = queueId
            addInactiveSongs = songs
            return addInactiveResult
        }

        override suspend fun renameQueue(queueId: String, name: String): Boolean {
            renameCount += 1
            renamedName = name
            val existing = loaded[queueId] ?: return false
            loaded[queueId] = existing.copy(queue = existing.queue.copy(displayName = name))
            publish()
            return true
        }

        override suspend fun deleteQueue(queueId: String): Boolean {
            deleteCount += 1
            val removed = loaded.remove(queueId) != null
            publish()
            return removed
        }

        override suspend fun removeEntry(queueId: String, entryId: String): Boolean {
            removeEntryCount += 1
            return true
        }

        override suspend fun removeEntryForUndo(
            queueId: String,
            entryId: String
        ): PlaybackQueueEntryRemoval? {
            removeEntryCount += 1
            removeGate?.await()
            if (!removeSucceeds) return null
            return PlaybackQueueEntryRemoval(
                queueId = queueId,
                entry = PlaybackQueueEntryEntity(entryId, queueId, 1L, null, 1, 1),
                resolvedItem = null,
                wasActive = queueId == activeQueueId,
                originalCurrentEntryId = "first",
                originalCurrentPositionMs = 400L
            )
        }

        override suspend fun playEntry(queueId: String, entryId: String): Boolean {
            playedEntry = queueId to entryId
            return queueId == activeQueueId
        }

        override suspend fun undoRemoveEntry(removal: PlaybackQueueEntryRemoval): Boolean {
            undoCount += 1
            lastUndo = removal
            return true
        }

        override suspend fun reorderEntry(
            queueId: String,
            entryId: String,
            toPlaybackOrder: Int
        ): Boolean {
            reorderEntryCount += 1
            lastReorder = Triple(queueId, entryId, toPlaybackOrder)
            return true
        }

        private fun publish() {
            queueFlow.value = loaded.values.map(LoadedQueueForUi::queue)
        }
    }

    private companion object {
        fun queue(id: String, name: String, currentEntry: String, song: Song) =
            LoadedQueueForUi(
                queue = PlaybackQueueEntity(
                    queueId = id,
                    displayName = name,
                    createdAt = 1L,
                    updatedAt = 2L,
                    lastActiveAt = 3L,
                    sourceType = null,
                    sourceKey = null,
                    currentEntryId = currentEntry,
                    currentPositionMs = 400L,
                    shuffleEnabled = false,
                    repeatMode = PersistedQueueRepeatMode.OFF
                ),
                entries = listOf(
                    LoadedQueueEntryForUi(
                        entry = PlaybackQueueEntryEntity(
                            entryId = currentEntry,
                            queueId = id,
                            trackIdentityId = song.id,
                            localTrackBindingId = null,
                            baseOrder = 0,
                            playbackOrder = 0
                        ),
                        song = song
                    )
                )
            )

        fun queueWithEntries(
            id: String,
            name: String,
            currentEntry: String,
            entries: List<Pair<String, Song>>
        ) = LoadedQueueForUi(
            queue = PlaybackQueueEntity(
                queueId = id,
                displayName = name,
                createdAt = 1L,
                updatedAt = 2L,
                lastActiveAt = 3L,
                sourceType = null,
                sourceKey = null,
                currentEntryId = currentEntry,
                currentPositionMs = 400L,
                shuffleEnabled = false,
                repeatMode = PersistedQueueRepeatMode.OFF
            ),
            entries = entries.mapIndexed { index, (entryId, entrySong) ->
                LoadedQueueEntryForUi(
                    entry = PlaybackQueueEntryEntity(
                        entryId = entryId,
                        queueId = id,
                        trackIdentityId = entrySong.id,
                        localTrackBindingId = null,
                        baseOrder = index,
                        playbackOrder = index
                    ),
                    song = entrySong
                )
            }
        )

        fun song(id: Long): Song {
            val uri = mock(Uri::class.java)
            `when`(uri.toString()).thenReturn("content://media/$id")
            return Song(
                id = id,
                title = "Song $id",
                artist = "Artist",
                album = "Album",
                trackNumber = id.toInt(),
                duration = 180_000L,
                uri = uri,
                filePath = "/music/$id.flac",
                folderPath = "/music",
                albumArtUri = null,
                volumeName = "external",
                displayName = "$id.flac",
                relativePath = "Music/",
                fileSizeBytes = 1_000L,
                dateModifiedEpochSeconds = 1L
            )
        }
    }
}
