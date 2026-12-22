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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import androidx.glance.text.FontWeight
import androidx.glance.text.TextStyle
import java.util.Locale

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
                val stateCount by PriceDataRepo.currentPrice.collectAsState()

                GlanceContent(stateCount, PriceDataRepo.change)
            }
        }
    }

    @Composable
    fun GlanceContent(stateCount: Float, change: Int) {
        Small(stateCount, change)
    }

    @Composable
    private fun Small(stateCount: Float, change: Int) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.background)
                .padding(6.dp)
        ) {
            StockDisplay(stateCount, change)
        }
    }

    @Composable
    private fun StockDisplay(stateCount: Float, change: Int) {
        val color = when {
            change > 0 -> GlanceTheme.colors.primary
            change < 0 -> GlanceTheme.colors.error
            else -> GlanceTheme.colors.onBackground
        }

        val textStyle = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )

        Text(
            text = PriceDataRepo.ticker,
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = GlanceTheme.colors.onBackground
            )
        )

        Text(
            text = String.format(Locale.US, "%.2f", stateCount),
            style = textStyle
        )

        Text(
            text = "$change %",
            style = textStyle
        )
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 100)
@Composable
fun StockWidgetPreview() {
    GlanceTheme {
        StockAppWidget().GlanceContent(24.37f, -16)
    }
}