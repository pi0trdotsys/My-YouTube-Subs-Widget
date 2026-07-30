package com.devqube.mysubs.widget

import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.devqube.mysubs.work.WorkScheduler

class SubsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SubsWidget()

    override fun onUpdate(
        context: Context,
        appWidgetManager: android.appwidget.AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        // Gdy pojawia się pierwszy widget, upewnij się, że cykliczne odpytania działają.
        WorkScheduler.ensureScheduled(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WorkScheduler.ensureScheduled(context)
        WorkScheduler.runOnce(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
    }
}
