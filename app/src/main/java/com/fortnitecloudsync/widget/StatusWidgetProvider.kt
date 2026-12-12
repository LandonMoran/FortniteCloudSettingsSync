package com.fortnitecloudsync.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.fortnitecloudsync.MainActivity
import com.fortnitecloudsync.R
import com.fortnitecloudsync.data.StatusCache

/**
 * The home screen widget: the same spoken status line, and one button for his
 * usual mode. Both are plain, focusable controls; TalkBack reads the line and the
 * button name, and one tap switches.
 */
class StatusWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id ->
            appWidgetManager.updateAppWidget(id, views(context))
        }
    }

    companion object {

        /** Redraw every placed widget with the latest status line. */
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(
                ComponentName(context, StatusWidgetProvider::class.java)
            )
            if (ids.isEmpty()) return
            ids.forEach { id -> manager.updateAppWidget(id, views(context)) }
        }

        private fun views(context: Context): RemoteViews {
            val line = StatusCache.line(context)
            val views = RemoteViews(context.packageName, R.layout.widget_status)
            views.setTextViewText(R.id.widget_status, line)
            views.setContentDescription(R.id.widget_status, line)
            views.setTextViewText(R.id.widget_switch, context.getString(R.string.widget_switch))
            views.setContentDescription(R.id.widget_switch, context.getString(R.string.widget_switch))
            views.setOnClickPendingIntent(
                R.id.widget_switch,
                PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java)
                        .setAction(MainActivity.ACTION_QUICK_SWITCH),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            return views
        }
    }
}
