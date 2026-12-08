package io.github.rsgarrido.sazanami.data

/** Pre-Phase-2 metadata identity retained for database and backup compatibility only. */
fun Song.stableKey(): String {
    return stableSongKey(
        title = title,
        artist = artist,
        album = album,
        duration = duration
    )
}

fun stableSongKey(
    title: String,
    artist: String,
    album: String,
    duration: Long
): String {
    val rawKey = listOf(
        title.normalizedForStableKey(),
        artist.normalizedForStableKey(),
        album.normalizedForStableKey(),
        duration.toString()
    ).joinToString("|")

    return rawKey.identitySha256()
}

private fun String.normalizedForStableKey(): String {
    return trim()
        .lowercase()
        .replace(identityWhitespace, " ")
}
