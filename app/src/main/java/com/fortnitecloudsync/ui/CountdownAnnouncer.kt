package com.fortnitecloudsync.ui

import android.content.Context
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager

/**
 * Speaks one countdown sentence with the phone's own speech output.
 *
 * The event is `TYPE_ANNOUNCEMENT`, which TalkBack puts in its queue instead of
 * cutting in. A TalkBack sentence that is being read finishes first, so the count
 * never talks over the screen reader. Nothing is spoken when no screen reader is
 * running.
 */
object CountdownAnnouncer {

    fun announce(context: Context, sentence: String) {
        if (sentence.isBlank()) return
        val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
            ?: return
        if (!manager.isEnabled) return
        val event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_ANNOUNCEMENT)
        event.packageName = context.packageName
        event.className = CountdownAnnouncer::class.java.name
        event.text.add(sentence)
        manager.sendAccessibilityEvent(event)
    }
}
