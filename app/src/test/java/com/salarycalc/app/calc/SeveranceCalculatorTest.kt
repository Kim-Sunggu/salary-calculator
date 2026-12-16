package com.salarycalc.app.calc

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeveranceCalculatorTest {
    @Test fun twoYears() {
        val r = SeveranceCalculator.calculate(
            SeveranceInput(LocalDate.of(2024, 1, 1), LocalDate.of(2025, 12, 31), 9_000_000),
        )
        assertTrue(r.eligible)
        assertEquals(731L, r.serviceDays)   // 2024-01-01 ~ 2026-01-01 (윤년 포함)
        assertEquals(92L, r.periodDays)     // 2025-10-01 ~ 2026-01-01
        val daily = 9_000_000.0 / 92
        assertEquals(daily, r.averageDailyWage, 0.001)
        assertEquals((daily * 30 * 731 / 365).toLong(), r.severancePay)
    }

    @Test fun bonusAndLeavePayIncludedAtThreeTwelfths() {
        val r = SeveranceCalculator.calculate(
            SeveranceInput(LocalDate.of(2020, 3, 1), LocalDate.of(2025, 2, 28), 9_000_000, 4_000_000, 1_200_000),
        )
        assertEquals((9_000_000 + 1_000_000 + 300_000).toDouble() / r.periodDays, r.averageDailyWage, 0.001)
    }

    @Test fun lessThanOneYearNotEligible() {
        val r = SeveranceCalculator.calculate(
            SeveranceInput(LocalDate.of(2025, 1, 2), LocalDate.of(2025, 12, 31), 9_000_000),
        )
        assertFalse(r.eligible)
        assertEquals(0L, r.severancePay)
    }
}
