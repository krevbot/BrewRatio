package com.krevbot.brewratio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BrewMathTest {
    @Test fun defaultRetentionUsesMeasuredChemexEstimate() {
        val result = BrewMath.calculate(52.0, 14.0)
        assertEquals(728.0, result.waterGrams, 0.0001)
        assertEquals(83.2, result.retainedWaterGrams, 0.0001)
        assertEquals(644.8, result.beverageGrams, 0.0001)
        assertEquals(21.8, result.beverageOunces, 0.1)
    }

    @Test fun measuredBrewCanSetRetentionEstimate() {
        val result = BrewMath.calculate(52.0, 729.0 / 52.0, 81.0 / 52.0)
        assertEquals(729.0, result.waterGrams, 0.0001)
        assertEquals(648.0, result.beverageGrams, 0.0001)
    }

    @Test fun ratioPresetsChangeWaterAndYield() {
        assertEquals(432.0, BrewMath.calculate(30.0, 14.0).waterGrams, 0.0001)
        assertEquals(480.0, BrewMath.calculate(30.0, 16.0).waterGrams, 0.0001)
    }

    @Test fun reverseCalculationHitsRequestedYield() {
        val beans = BrewMath.coffeeForTargetBeverage(16.0, 12.0)
        assertEquals(16.0, BrewMath.calculate(beans, 12.0).beverageOunces, 0.0001)
    }

    @Test fun rejectsInvalidCoffeeWeight() {
        assertThrows(IllegalArgumentException::class.java) { BrewMath.calculate(0.0, 12.0) }
    }

    @Test fun rejectsRatioAtOrBelowRetentionForReverseMode() {
        assertThrows(IllegalArgumentException::class.java) { BrewMath.coffeeForTargetBeverage(16.0, 2.0, 2.0) }
    }
}
