package com.salarycalc.app.calc

import org.junit.Assert.assertEquals
import org.junit.Test

/** 기댓값은 소득세법 시행령 별표2 (2026. 2. 27. 개정) 원문 표 값 */
class IncomeTaxTest {
    private val r = RateTable.Y2026

    @Test fun belowTableIsZero() = assertEquals(0L, IncomeTax.monthly(700_000, 1, 0, r))

    @Test fun row2800() {
        assertEquals(56_800L, IncomeTax.monthly(2_800_000, 1, 0, r))
        assertEquals(39_300L, IncomeTax.monthly(2_805_000, 2, 0, r))
    }

    @Test fun row3000() {
        assertEquals(74_350L, IncomeTax.monthly(3_000_000, 1, 0, r))
        assertEquals(56_850L, IncomeTax.monthly(3_019_999, 2, 0, r))
        assertEquals(3_600L, IncomeTax.monthly(3_000_000, 10, 0, r))
    }

    @Test fun row5000Family3() = assertEquals(237_850L, IncomeTax.monthly(5_000_000, 3, 0, r))

    @Test fun exactly10M() = assertEquals(1_507_400L, IncomeTax.monthly(10_000_000, 1, 0, r))

    @Test fun over10M() {
        // 1,507,400 + 2,000,000 × 98% × 35% + 25,000
        assertEquals(2_218_400L, IncomeTax.monthly(12_000_000, 1, 0, r))
        // 1,507,400 + 1,397,000 + 1,000,000 × 98% × 38%
        assertEquals(3_276_800L, IncomeTax.monthly(15_000_000, 1, 0, r))
    }

    @Test fun childDeduction() {
        assertEquals(31_940L - 20_830, IncomeTax.monthly(3_000_000, 3, 1, r))
        assertEquals(237_850L - 45_830, IncomeTax.monthly(5_000_000, 3, 2, r))
        assertEquals(219_100L - 45_830 - 33_330, IncomeTax.monthly(5_000_000, 4, 3, r))
        // 음수면 0
        assertEquals(0L, IncomeTax.monthly(2_800_000, 5, 4, r))
    }

    @Test fun familyOver11() {
        val t10 = IncomeTax.tableTax(5_000_000, 10, r)
        val t11 = IncomeTax.tableTax(5_000_000, 11, r)
        assertEquals(t11 - (t10 - t11) * 2, IncomeTax.tableTax(5_000_000, 13, r))
    }
}
