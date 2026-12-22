package com.masters.glanceexample.glance

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class StockAppWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget = StockAppWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        PriceDataRepo.update()
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        StockAppWidget.stopPeriodicUpdates()
    }
}