package io.github.rsgarrido.sazanami

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.rsgarrido.sazanami.data.ListeningNativeTrackResolver
import io.github.rsgarrido.sazanami.data.PlaybackQueueEntryDraft
import io.github.rsgarrido.sazanami.data.PlaybackQueueRepository
import io.github.rsgarrido.sazanami.data.SongReference
import io.github.rsgarrido.sazanami.data.local.AppDatabase
import io.github.rsgarrido.sazanami.player.ListeningMediaItemEvidence
import io.github.rsgarrido.sazanami.player.LivePlaybackQueueItem
import io.github.rsgarrido.sazanami.player.RoomPlaybackQueueTrackAccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ListeningNativeTrackResolverTest {
    private lateinit var database: AppDatabase
    private lateinit var resolver: ListeningNativeTrackResolver

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java
        ).build()
        resolver = ListeningNativeTrackResolver(database) { 123L }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun exactReferenceReusesBindingAndIdentity() = runBlocking {
        val first = resolver.resolveOrCreate("local:first", reference(mediaStoreId = 1L))
        val second = resolver.resolveOrCreate("local:first", reference(mediaStoreId = 1L))

        assertEquals(first, second)
        assertEquals(1, database.listeningTrackIdentityDao().getAll().size)
        assertEquals(1, database.localTrackBindingDao().getForTrackIdentity(first.trackIdentityId).size)
    }

    @Test
    fun duplicateLookingLocalTracksNeverMergeByMetadata() = runBlocking {
        val first = resolver.resolveOrCreate("local:first", reference(mediaStoreId = 1L))
        val second = resolver.resolveOrCreate("local:second", reference(mediaStoreId = 2L))

        assertNotEquals(first.trackIdentityId, second.trackIdentityId)
        assertNotEquals(first.localTrackBindingId, second.localTrackBindingId)
        assertEquals(2, database.listeningTrackIdentityDao().getAll().size)
    }

    @Test
    fun librarySizeQueueRetainsOccurrenceOrderAndFirstEvidenceAcrossLookupChunks() = runBlocking {
        val existing = resolver.resolveOrCreate("local:3", reference(3L).copy(displayName = "original.flac"))
        val access = RoomPlaybackQueueTrackAccess(database, { emptyList() }, resolver)
        fun item(entryId: String, key: Int, displayName: String) = LivePlaybackQueueItem(
            entryId,
            ListeningMediaItemEvidence(entryId, "local:$key", reference(key.toLong()).copy(displayName = displayName))
        )
        val items = (1..1_050).map { item("entry-$it", it, "$it.flac") } +
            item("second-occurrence", 1, "later-name.flac")
        val identified = access.identify(items)
        assertEquals(items, identified.map { it.liveItem })
        assertEquals(identified.first().trackIdentityId, identified.last().trackIdentityId)
        assertEquals(identified.first().localTrackBindingId, identified.last().localTrackBindingId)
        assertEquals(existing.trackIdentityId, identified[2].trackIdentityId)
        assertEquals("1.flac", database.localTrackBindingDao().getByReferenceKey("local:1")!!.displayName)
        assertEquals("original.flac", database.localTrackBindingDao().getByReferenceKey("local:3")!!.displayName)
        assertEquals(1_050, database.listeningTrackIdentityDao().getAll().size)
        assertEquals(identified, access.identify(items))
        val drafts = identified.mapIndexed { index, item ->
            PlaybackQueueEntryDraft(item.trackIdentityId, item.localTrackBindingId, index, index, item.liveItem.entryId)
        }
        val queues = PlaybackQueueRepository(database)
        val queue = queues.createQueue("Across chunks", drafts)
        assertEquals(items.map { it.entryId }, queue.entries.map { it.entryId })
        val bad = drafts.last().copy(entryId = "bad", baseOrder = 0, playbackOrder = 0, localTrackBindingId = drafts[1].localTrackBindingId)
        val failure = runCatching { queues.createQueue("Invalid owner", listOf(bad)) }.exceptionOrNull()
        assertEquals("Local binding ${bad.localTrackBindingId} does not belong to track identity ${bad.trackIdentityId}", failure?.message)
    }

    @Test
    fun overlappingBatchAndIndividualResolutionReuseTheSameRows() = runBlocking {
        val references = (1..510).associate { "local:$it" to reference(it.toLong()) }
        val batch = async(Dispatchers.IO) { resolver.resolveOrCreateAll(references) }
        val sameBatch = async(Dispatchers.IO) { resolver.resolveOrCreateAll(references.toList().reversed().toMap()) }
        val single = async(Dispatchers.IO) { resolver.resolveOrCreate("local:8", reference(8L)) }
        assertEquals(batch.await(), sameBatch.await())
        assertEquals(batch.await().getValue("local:8"), single.await())
        assertEquals(references.size, database.listeningTrackIdentityDao().getAll().size)
    }

    @Test
    fun exactCurrentReferenceReactivatesAndRefreshesItsBindingWithoutChangingIdentity() =
        runBlocking {
            val first = resolver.resolveOrCreate("local:first", reference(mediaStoreId = 1L))
            database.openHelper.writableDatabase.execSQL(
                "UPDATE local_track_bindings SET missingSince = 99, displayName = 'stale.flac' " +
                    "WHERE id = ?",
                arrayOf(first.localTrackBindingId)
            )

            val second = resolver.resolveOrCreate(
                "local:first",
                reference(mediaStoreId = 1L).copy(displayName = "current.flac"),
                refreshExistingBinding = true
            )

            assertEquals(first, second)
            val binding = database.localTrackBindingDao().getById(first.localTrackBindingId!!)!!
            assertEquals("current.flac", binding.displayName)
            assertEquals(123L, binding.lastSeenAt)
            assertNull(binding.missingSince)
            assertEquals(1, database.listeningTrackIdentityDao().getAll().size)
        }

    private fun reference(mediaStoreId: Long) = SongReference(
        mediaStoreId = mediaStoreId,
        volumeName = "external",
        contentUri = "content://media/$mediaStoreId",
        relativePath = "Music/",
        displayName = "$mediaStoreId.flac",
        fileSizeBytes = 1_000L,
        dateModifiedEpochSeconds = 2_000L,
        duration = 60_000L,
        title = "Same title",
        artist = "Same artist",
        album = "Same album",
        legacyStableKey = "same-legacy-key",
        portableKey = "portable:v1:same",
        portableKeyVersion = 1
    )
}
