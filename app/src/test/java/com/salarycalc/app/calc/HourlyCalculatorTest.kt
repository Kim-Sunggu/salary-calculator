package com.salarycalc.app.calc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HourlyCalculatorTest {
    @Test fun fullTimeMinimumWage2026() {
        val r = HourlyCalculator.calculate(10_320, 40.0, RateTable.Y2026)
        assertEquals(8.0, r.holidayHours, 0.0)
        assertEquals(82_560L, r.weeklyHolidayPay)
        assertEquals(209.0, r.monthlyPaidHours, 0.0)
        assertEquals(2_156_880L, r.monthlyTotal)
        assertFalse(r.belowMinimumWage)
    }

    @Test fun minimumMonthly2027() {
        assertEquals(2_236_300L, HourlyCalculator.calculate(10_700, 40.0, RateTable.Y2027).monthlyTotal)
    }

    @Test fun partTime20Hours() {
        val r = HourlyCalculator.calculate(10_320, 20.0, RateTable.Y2026)
        assertEquals(4.0, r.holidayHours, 0.0)
        assertEquals(41_280L, r.weeklyHolidayPay)
    }

    @Test fun under15HoursNoHolidayPay() {
        val r = HourlyCalculator.calculate(10_320, 14.0, RateTable.Y2026)
        assertEquals(0L, r.weeklyHolidayPay)
    }

    @Test fun over40HoursCapsHolidayAt8() {
        assertEquals(8.0, HourlyCalculator.calculate(12_000, 52.0, RateTable.Y2026).holidayHours, 0.0)
    }

    @Test fun belowMinimumFlag() {
        assertTrue(HourlyCalculator.calculate(10_000, 40.0, RateTable.Y2026).belowMinimumWage)
    }
}
