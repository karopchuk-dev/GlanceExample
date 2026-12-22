package com.masters.glanceexample.glance

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import kotlinx.coroutines.*

class StockAppWidget : GlanceAppWidget() {

    companion object {

        private var updateJob: Job? = null

        @Synchronized
        private fun startPeriodicUpdates(context: Context) {
            if (updateJob?.isActive == true) return

            val appContext = context.applicationContext

            if (PriceDataRepo.currentPrice.value == 0f) {
                PriceDataRepo.update()
            }

            updateJob = CoroutineScope(Dispatchers.Default).launch {
                while (isActive) {
                    delay(20_000L)

                    PriceDataRepo.update()

                    Log.d(
                        "PriceUpdate",
                        "Price: ${PriceDataRepo.currentPrice.value}"
                    )

                    StockAppWidget().updateAll(appContext)
                }
            }
        }

        @Synchronized
        fun stopPeriodicUpdates() {
            updateJob?.cancel()
            updateJob = null
        }
    }

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        startPeriodicUpdates(context)

        provideContent {
            GlanceTheme {
                GlanceContent()
            }
        }
    }

    @Composable
    fun GlanceContent() {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.background)
                .padding(8.dp)
        ) {
            Text("Demo")
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 100)
@Composable
fun StockWidgetPreview() {
    GlanceTheme {
        StockAppWidget().GlanceContent()
    }
}