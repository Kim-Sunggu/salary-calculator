package com.salarycalc.app.calc

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class SeveranceInput(
    val joinDate: LocalDate,
    /** 마지막 근무일. 퇴직일은 그 다음 날 */
    val lastWorkDate: LocalDate,
    /** 퇴직 전 3개월 임금 총액 (세전) */
    val threeMonthWages: Long,
    /** 연간 상여금 총액 */
    val annualBonus: Long = 0,
    /** 연차수당 (전년도 미사용분) */
    val annualLeavePay: Long = 0,
)

data class SeveranceResult(
    val serviceDays: Long,
    val periodDays: Long,
    val averageDailyWage: Double,
    val severancePay: Long,
    val eligible: Boolean,
)

object SeveranceCalculator {
    fun calculate(input: SeveranceInput): SeveranceResult {
        val retireDate = input.lastWorkDate.plusDays(1)
        val serviceDays = ChronoUnit.DAYS.between(input.joinDate, retireDate)
        val periodDays = ChronoUnit.DAYS.between(retireDate.minusMonths(3), retireDate)
        val wages = input.threeMonthWages +
            input.annualBonus * 3.0 / 12 +
            input.annualLeavePay * 3.0 / 12
        val daily = if (periodDays > 0) wages / periodDays else 0.0
        val eligible = serviceDays >= 365
        val pay = if (eligible) (daily * 30 * serviceDays / 365).toLong() else 0L
        return SeveranceResult(serviceDays, periodDays, daily, pay, eligible)
    }
}
