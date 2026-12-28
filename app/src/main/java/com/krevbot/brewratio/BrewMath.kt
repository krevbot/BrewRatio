package com.krevbot.brewratio

import kotlin.math.roundToInt

/**
 * Pour-over brewing math. A ratio of 1:14 means 14 g water per 1 g dry coffee.
 * Beverage yield is an estimate because grounds and filter retain water.
 */
object BrewMath {
    const val GRAMS_PER_US_FL_OZ = 29.5735295625
    const val DEFAULT_RETENTION_GRAMS_PER_GRAM = 1.6

    data class BrewResult(
        val coffeeGrams: Double,
        val ratio: Double,
        val waterGrams: Double,
        val retainedWaterGrams: Double,
        val beverageGrams: Double,
        val beverageOunces: Double
    )

    fun calculate(
        coffeeGrams: Double,
        ratio: Double,
        retentionGramsPerGram: Double = DEFAULT_RETENTION_GRAMS_PER_GRAM
    ): BrewResult {
        require(coffeeGrams > 0.0) { "Coffee weight must be greater than zero." }
        require(ratio > 0.0) { "Ratio must be greater than zero." }
        require(retentionGramsPerGram >= 0.0) { "Retention cannot be negative." }
        val water = coffeeGrams * ratio
        val retained = coffeeGrams * retentionGramsPerGram
        val beverage = (water - retained).coerceAtLeast(0.0)
        return BrewResult(coffeeGrams, ratio, water, retained, beverage, beverage / GRAMS_PER_US_FL_OZ)
    }

    fun coffeeForTargetBeverage(
        targetOunces: Double,
        ratio: Double,
        retentionGramsPerGram: Double = DEFAULT_RETENTION_GRAMS_PER_GRAM
    ): Double {
        require(targetOunces > 0.0) { "Target volume must be greater than zero." }
        require(ratio > retentionGramsPerGram) { "Ratio must exceed the water-retention estimate." }
        return targetOunces * GRAMS_PER_US_FL_OZ / (ratio - retentionGramsPerGram)
    }

    fun formatGrams(value: Double): String = if (value >= 100.0) value.roundToInt().toString() else "%.1f".format(value)
    fun formatOunces(value: Double): String = "%.1f".format(value)
}
