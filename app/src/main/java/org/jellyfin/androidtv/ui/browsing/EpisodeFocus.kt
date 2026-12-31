package org.jellyfin.androidtv.ui.browsing

import org.jellyfin.androidtv.ui.itemhandling.BaseRowItem
import java.time.LocalDateTime

internal data class EpisodeProgress(
	val finished: Boolean,
	val inProgress: Boolean,
	val lastPlayed: LocalDateTime?,
)

internal fun initialEpisodePosition(items: Iterable<Any>): Int = resumeIndex(items.map { row ->
	val data = (row as? BaseRowItem)?.baseItem?.userData
	EpisodeProgress(data?.played == true, (data?.playbackPositionTicks ?: 0L) > 0L, data?.lastPlayedDate)
})

// Use the actual sorted rows so missing episodes and season changes need no number arithmetic.
internal fun resumeIndex(episodes: List<EpisodeProgress>): Int {
	val latest = episodes.indices
		.filter { episodes[it].inProgress || episodes[it].finished }
		.maxWithOrNull(compareBy<Int> { episodes[it].lastPlayed }.thenBy { episodes[it].inProgress }.thenBy { it })
		?: return 0
	if (episodes[latest].inProgress) return latest
	return (latest + 1 until episodes.size).firstOrNull { !episodes[it].finished || episodes[it].inProgress }
		?: latest
}
