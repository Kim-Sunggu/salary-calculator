package com.salarycalc.app.calc

import org.junit.Assert.assertEquals
import org.junit.Test

class SalaryCalculatorTest {
    @Test fun annual36M_2026() {
        val res = SalaryCalculator.calculate(SalaryInput(36_000_000, 200_000, 1, 0), RateTable.Y2026)
        assertEquals(3_000_000L, res.monthlyGross)
        assertEquals(133_000L, res.pension)      // 2,800,000 × 4.75%
        assertEquals(100_660L, res.health)       // 2,800,000 × 3.595%
        assertEquals(13_220L, res.longTermCare)  // 100,660 × 13.14%, 10원 미만 절사
        assertEquals(25_200L, res.employment)    // 2,800,000 × 0.9%
        assertEquals(56_800L, res.incomeTax)
        assertEquals(5_680L, res.localIncomeTax)
        assertEquals(2_665_440L, res.monthlyNet)
    }

    @Test fun pensionCappedAtMaxBase() {
        val res = SalaryCalculator.calculate(SalaryInput(120_000_000, 0, 1, 0), RateTable.Y2026)
        assertEquals(313_020L, res.pension) // 6,590,000 × 4.75% = 313,025 → 10원 미만 절사
    }

    @Test fun severanceIncludedDividesBy13() {
        val res = SalaryCalculator.calculate(SalaryInput(39_000_000, 200_000, 1, 0, severanceIncluded = true), RateTable.Y2026)
        assertEquals(3_000_000L, res.monthlyGross)
    }

    @Test fun year2027UsesNewPensionRate() {
        val res = SalaryCalculator.calculate(SalaryInput(36_000_000, 200_000, 1, 0), RateTable.Y2027)
        assertEquals(140_000L, res.pension)      // 2,800,000 × 5.0%
        assertEquals(13_990L, res.longTermCare)  // 100,660 × 13.90%
    }

    @Test fun rateTableFallback() {
        assertEquals(2027, RateTable.forYear(2030).year)
        assertEquals(2026, RateTable.forYear(2020).year)
    }
}
