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
import androidx.compose.ui.unit.DpSize
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.Alignment
import androidx.glance.layout.size
import com.masters.glanceexample.R
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback

class StockAppWidget : GlanceAppWidget() {

    companion object {

        private var updateJob: Job? = null
        private val smallMode = DpSize(100.dp, 80.dp)
        private val mediumMode = DpSize(120.dp, 120.dp)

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

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(smallMode, mediumMode)
    )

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
        val size = LocalSize.current

        if (
            size.width >= mediumMode.width &&
            size.height >= mediumMode.height
        ) {
            Medium(stateCount, change)
        } else {
            Small(stateCount, change)
        }
    }

    @Composable
    private fun Small(stateCount: Float, change: Int) {
        Column(
            modifier = GlanceModifier
                .clickable(actionRunCallback<RefreshPriceAction>())
                .fillMaxSize()
                .background(GlanceTheme.colors.background)
                .padding(6.dp)
        ) {
            StockDisplay(stateCount, change)
        }
    }

    @Composable
    private fun Medium(stateCount: Float, change: Int) {
        Column(
            horizontalAlignment =
                Alignment.Horizontal.CenterHorizontally,
            modifier = GlanceModifier
                .clickable(actionRunCallback<RefreshPriceAction>())
                .fillMaxSize()
                .cornerRadius(15.dp)
                .background(GlanceTheme.colors.background)
                .padding(6.dp)
        ) {
            StockDisplay(stateCount, change)

            if (change != 0) {
                Image(
                    provider = ImageProvider(
                        if (change > 0) {
                            R.drawable.up_arrow
                        } else {
                            R.drawable.down_arrow
                        }
                    ),
                    contentDescription = if (change > 0) {
                        "Price increased"
                    } else {
                        "Price decreased"
                    },
                    modifier = GlanceModifier.size(36.dp)
                )
            }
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

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
fun StockWidgetMediumPreview() {
    GlanceTheme {
        StockAppWidget().GlanceContent(21.13f, -37)
    }
}