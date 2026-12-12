package com.fortnitecloudsync.data

import android.content.Context

/**
 * The last spoken status line and his usual mode, kept for the home screen
 * shortcut. The shortcut says the line without opening the app to read the party
 * first, so the app writes this whenever the line changes.
 */
object StatusCache {

    private const val PREFS = "status-cache"
    private const val LINE = "line"
    private const val MODE = "mode"
    private const val TEAM = "team"
    private const val FILL = "fill"

    fun save(context: Context, line: String, usual: UsualMode) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(LINE, line)
            .putString(MODE, usual.modeKey)
            .putString(TEAM, usual.teamKey)
            .putBoolean(FILL, usual.fill)
            .apply()
    }

    fun line(context: Context?): String {
        if (context == null) return PartyStatusLine.noParty(UsualMode())
        return context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(LINE, null)
            ?: PartyStatusLine.noParty(usualMode(context))
    }

    fun usualMode(context: Context): UsualMode {
        val prefs = context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return UsualMode(
            modeKey = prefs.getString(MODE, null) ?: "zero-build",
            teamKey = prefs.getString(TEAM, null) ?: "solo",
            fill = prefs.getBoolean(FILL, false)
        )
    }
}
