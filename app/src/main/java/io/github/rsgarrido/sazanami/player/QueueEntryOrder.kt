package io.github.rsgarrido.sazanami.player

/** Prefer remembered occurrences, then the supplied base order, then timeline order. */
internal inline fun <T> orderedLiveEntryIds(
    entries: List<T>,
    preferred: List<String>,
    fallback: List<String> = emptyList(),
    entryId: (T) -> String
): List<String> {
    val remaining = entries.mapTo(linkedSetOf(), entryId)
    return buildList(remaining.size) {
        preferred.filterTo(this, remaining::contains)
        preferred.forEach(remaining::remove)
        if (remaining.isNotEmpty()) {
            fallback.filterTo(this, remaining::contains)
            fallback.forEach(remaining::remove)
            addAll(remaining)
        }
    }
}

/** Match repeated track references to their occurrences in timeline order. */
internal inline fun <T> queueEntryIdsInTrackOrder(
    entries: List<T>,
    trackOrder: List<String>,
    requireEveryTrack: Boolean,
    entryId: (T) -> String,
    trackKey: (T) -> String
): List<String>? {
    if (trackOrder.isEmpty() ||
        (entries.size == trackOrder.size && entries.indices.all { trackKey(entries[it]) == trackOrder[it] })
    ) return entries.map(entryId)

    val positionsByTrack = HashMap<String, ArrayDeque<Int>>()
    entries.forEachIndexed { index, entry ->
        positionsByTrack.getOrPut(trackKey(entry)) { ArrayDeque() }.addLast(index)
    }
    val matched = BooleanArray(entries.size)
    return buildList(entries.size) {
        for (key in trackOrder) {
            val index = positionsByTrack[key]?.removeFirstOrNull()
            if (index == null) {
                if (requireEveryTrack) return null
            } else {
                matched[index] = true
                add(entryId(entries[index]))
            }
        }
        entries.forEachIndexed { index, entry -> if (!matched[index]) add(entryId(entry)) }
    }
}
