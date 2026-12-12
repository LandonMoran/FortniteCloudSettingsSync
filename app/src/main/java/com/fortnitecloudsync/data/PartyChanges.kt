package com.fortnitecloudsync.data

/**
 * What changed in the party, as one plain sentence per member.
 *
 * The app keeps the members of the last read; after the next read it compares the
 * two and says who joined and who left. Names are said, never account ids.
 */
object PartyChanges {

    fun sentences(before: Map<String, String>, after: Map<String, String>): List<String> {
        val joined = after.keys - before.keys
        val left = before.keys - after.keys
        val said = mutableListOf<String>()
        for (id in joined.sortedBy { after[it]?.lowercase() }) {
            said.add(name(after[id]) + " joined your party.")
        }
        for (id in left.sortedBy { before[it]?.lowercase() }) {
            said.add(name(before[id]) + " left your party.")
        }
        return said
    }

    private fun name(value: String?): String = value?.takeIf { it.isNotBlank() } ?: "A player"
}
