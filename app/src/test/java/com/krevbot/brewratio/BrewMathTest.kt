package com.krevbot.brewratio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BrewMathTest {
    @Test fun thirtyGramsAtOneToTwelveUses360GramsWater() {
        val result = BrewMath.calculate(30.0, 12.0)
        assertEquals(360.0, result.waterGrams, 0.0001)
        assertEquals(300.0, result.beverageGrams, 0.0001)
        assertEquals(10.144, result.beverageOunces, 0.01)
    }
    @Test fun ratioPresetsChangeWaterAndYield() {
        assertEquals(420.0, BrewMath.calculate(30.0, 14.0).waterGrams, 0.0001)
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
