package com.fortnitecloudsync.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The hard rule from the owner: the app never says how much XP is left before
 * the next level. Epic publishes no table for it, so any such line would be a
 * made-up number.
 *
 * This test reads every Kotlin source in the app and the modules. It fails if
 * the banned wording appears anywhere, or if the Progress lines carry it.
 */
class WordingRuleTest {

    private val banned = listOf("XP to go", "to level", "remaining XP", "80,000")

    @Test
    fun no_source_says_how_much_xp_is_left() {
        val root = File("../..").canonicalFile
        assertTrue("the repository root was not found", root.isDirectory)

        val hits = ArrayList<String>()
        for (dir in sourceRoots(root)) {
            if (!dir.exists()) continue
            dir.walkTopDown()
                .filter { it.isFile && it.name.endsWith(".kt") }
                .filter { it.name != "WordingRuleTest.kt" }
                .forEach { file ->
                    val text = file.readText()
                    for (phrase in banned) {
                        if (text.contains(phrase)) hits.add("${file.path}: $phrase")
                    }
                }
        }

        assertEquals("banned wording found: $hits", emptyList<String>(), hits)
    }

    @Test
    fun the_progress_lines_carry_no_next_level_number() {
        val lines = listOf(
            ProgressText.level(20),
            ProgressText.xp(19175),
            ProgressText.accountLevel(6026),
            ProgressText.season(44),
            ProgressText.wins(7),
            ProgressText.progress(3, 5)
        )
        for (line in lines) {
            for (phrase in banned) {
                assertTrue("$line carries $phrase", !line.contains(phrase))
            }
        }
        // And the one thing the screen does say is the raw XP, not a total.
        assertEquals("19,175 XP", ProgressText.xp(19175))
    }

    private fun sourceRoots(root: File): List<File> = listOf(
        File(root, "app/src"),
        File(root, "kotlin-core/settings-core/src"),
        File(root, "kotlin-core/epic-auth/src"),
        File(root, "kotlin-core/cloudsync/src"),
        File(root, "kotlin-core/eosparties/src"),
        File(root, "kotlin-core/partysocial/src"),
        File(root, "kotlin-core/discovery/src"),
        File(root, "kotlin-core/locker/src"),
        File(root, "kotlin-core/shop/src"),
        File(root, "kotlin-core/progress/src")
    )
}
