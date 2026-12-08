package io.github.rsgarrido.sazanami.data

import android.net.Uri
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.mock

class SongReferenceResolverTest {
    @Test
    fun songAndArtistKeysRemainCompatibleWithSavedLibraries() {
        val identity = song(id = 1).songIdentity()

        assertEquals("local:v1:e4946aa7ec39586a306f7406819053c53e2a74f3125118d2db2d0210c0f4fdb4", identity.localKey)
        assertEquals("source:v1:cb6b9daada2f5f9aa6a21d27d9541617c2432c40c6fe097ce332bda6a2f4d04a", identity.sourceKey)
        assertEquals("file:v1:84626f439277e98ef7c9c293aa2fe7f6afe74e445ee362258775f1d8900a50d1", identity.fileSignatureKey)
        assertEquals("portable:v1:2b3891e6c885ad4d555789f0b97e69799b22f32671764b0ced80f7620b61e197", identity.portableKey)
        assertEquals("2b3891e6c885ad4d555789f0b97e69799b22f32671764b0ced80f7620b61e197", identity.legacyKey)
        assertEquals("artist_70b1e8e06785cae451496104850781f33faf6cc8e0777ecd3a9ccaaefb154b2d", artistIdentity("Artist").key)
    }

    @Test
    fun exactLocalIdentityWinsBeforeDuplicatePortableMetadata() {
        val first = song(id = 1, uri = "content://media/external/audio/1")
        val second = song(id = 2, uri = "content://media/external/audio/2")

        val result = SongReferenceResolver.resolve(first.toSongReference(), listOf(second, first))

        assertEquals(
            SongReferenceResolution.Resolved(first, SongReferenceMatchType.LOCAL),
            result
        )
    }

    @Test
    fun exactSourcePathResolvesAfterMetadataChanges() {
        val before = song(id = 1)
        val retagged = song(id = 22, title = "New title", artist = "New artist")
        val reference = before.toSongReference().copy(mediaStoreId = null, contentUri = "")

        val result = SongReferenceResolver.resolve(reference, listOf(retagged))

        assertEquals(
            SongReferenceResolution.Resolved(retagged, SongReferenceMatchType.SOURCE),
            result
        )
    }

    @Test
    fun fileSignatureResolvesUniqueMove() {
        val before = song(id = 1, relativePath = "Music/Old/")
        val moved = song(id = 9, relativePath = "Music/New/")
        val reference = before.toSongReference().copy(mediaStoreId = null, contentUri = "")

        val result = SongReferenceResolver.resolve(reference, listOf(moved))

        assertEquals(
            SongReferenceResolution.Resolved(moved, SongReferenceMatchType.FILE_SIGNATURE),
            result
        )
    }

    @Test
    fun portableIdentityResolvesAfterIdPathAndFilenameChange() {
        val before = song(id = 1)
        val restored = song(
            id = 33,
            uri = "content://media/card/audio/33",
            volumeName = "card",
            relativePath = "Restored/",
            displayName = "renamed.flac",
            fileSizeBytes = 99L
        )
        val reference = before.toSongReference().copy(mediaStoreId = null, contentUri = "")

        val result = SongReferenceResolver.resolve(reference, listOf(restored))

        assertEquals(
            SongReferenceResolution.Resolved(restored, SongReferenceMatchType.PORTABLE),
            result
        )
    }

    @Test
    fun legacyOnlyReferenceStillResolves() {
        val current = song(id = 7)
        val reference = SongReference(legacyStableKey = current.stableKey())

        val result = SongReferenceResolver.resolve(reference, listOf(current))

        assertEquals(
            SongReferenceResolution.Resolved(current, SongReferenceMatchType.LEGACY),
            result
        )
    }

    @Test
    fun duplicatePortableMetadataIsAmbiguousAndDeterministic() {
        val first = song(id = 2, relativePath = "B/")
        val second = song(id = 1, relativePath = "A/")
        val reference = SongReference(
            title = first.title,
            artist = first.artist,
            album = first.album,
            duration = first.duration,
            portableKey = first.songIdentity().portableKey.orEmpty()
        )

        val result = SongReferenceResolver.resolve(reference, listOf(first, second))

        assertTrue(result is SongReferenceResolution.Ambiguous)
        result as SongReferenceResolution.Ambiguous
        assertEquals(SongReferenceMatchType.PORTABLE, result.matchType)
        assertEquals(listOf(1L, 2L), result.candidates.map { it.id })
    }

    @Test
    fun blankUnknownMetadataDoesNotCreateUniversalPortableIdentity() {
        assertNull(portableMetadataKey("", "Unknown Artist", "Unknown Album", 120_000L))
        assertEquals(
            SongReferenceResolution.NotFound,
            SongReferenceResolver.resolve(
                SongReference(duration = 120_000L),
                listOf(song(id = 1, title = "", artist = "", album = ""))
            )
        )
    }

    @Test
    fun normalizationDoesNotDependOnDefaultLocale() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            val turkish = portableMetadataKey("  INDIGO  SKY ", "ARTIST", "ALBUM", 100L)
            Locale.setDefault(Locale.US)
            val english = portableMetadataKey("indigo sky", "artist", "album", 100L)
            assertEquals(english, turkish)
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    private fun song(
        id: Long,
        uri: String = "content://media/external/audio/$id",
        title: String = "Title",
        artist: String = "Artist",
        album: String = "Album",
        volumeName: String = "external_primary",
        relativePath: String = "Music/Album/",
        displayName: String = "track.flac",
        fileSizeBytes: Long = 12_000L
    ): Song {
        val mockedUri = mock(Uri::class.java)
        doReturn(uri).`when`(mockedUri).toString()
        return Song(
            id = id,
            title = title,
            artist = artist,
            album = album,
            trackNumber = 1,
            duration = 180_000L,
            uri = mockedUri,
            filePath = "/storage/$relativePath$displayName",
            folderPath = "/storage/${relativePath.trimEnd('/')}",
            albumArtUri = null,
            volumeName = volumeName,
            relativePath = relativePath,
            displayName = displayName,
            fileSizeBytes = fileSizeBytes,
            dateModifiedEpochSeconds = 1_700_000_000L
        )
    }
}
