package org.jellyfin.androidtv.ui.browsing

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDateTime

class EpisodeFocusTests : FunSpec({
	val today = LocalDateTime.of(2026, 1, 2, 12, 0)
	val fresh = EpisodeProgress(false, false, null)
	val partial = EpisodeProgress(false, true, today)
	val watched = EpisodeProgress(true, false, today)

	test("start at the first episode when there is no history") {
		resumeIndex(listOf(fresh, fresh)) shouldBe 0
	}
	test("prefer the most recent viewing even when going back to rewatch") {
		resumeIndex(listOf(fresh, partial.copy(finished = true), watched.copy(lastPlayed = today.minusDays(1)))) shouldBe 1
	}
	test("skip completed episodes after the last watched one") {
		resumeIndex(listOf(fresh, watched, watched.copy(lastPlayed = today.minusDays(1)), fresh)) shouldBe 3
	}
	test("stay on the finale when there is no next episode") {
		resumeIndex(listOf(watched, watched)) shouldBe 1
	}
	test("resume beyond the first page") {
		resumeIndex(List(125) { fresh } + partial) shouldBe 125
	}
})
