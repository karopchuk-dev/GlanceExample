package com.masters.glanceexample.glance

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

object PriceDataRepo {

    const val ticker = "GOOGL"

    private var previousPrice = 0f

    @Volatile
    var change = 0
        private set

    private val _currentPrice = MutableStateFlow(0f)

    val currentPrice = _currentPrice.asStateFlow()

    @Synchronized
    fun update() {
        previousPrice = _currentPrice.value

        val newPrice = Random.nextInt(20, 35) +
                Random.nextFloat()

        change = if (previousPrice > 0f) {
            ((newPrice - previousPrice) /
                    previousPrice * 100).toInt()
        } else {
            0
        }

        _currentPrice.value = newPrice
    }
}