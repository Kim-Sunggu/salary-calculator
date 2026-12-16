package com.salarycalc.app.calc

data class HourlyResult(
    /** 주 근로시간에 대한 기본급 */
    val weeklyBasePay: Long,
    /** 주휴시간 (시간) */
    val holidayHours: Double,
    /** 주휴수당 */
    val weeklyHolidayPay: Long,
    /** 주급 합계 */
    val weeklyTotal: Long,
    /** 월 환산액 (주 평균 4.345주) */
    val monthlyTotal: Long,
    /** 월 환산 유급시간 */
    val monthlyPaidHours: Double,
    /** 최저시급 미달 여부 */
    val belowMinimumWage: Boolean,
)

object HourlyCalculator {
    const val WEEKS_PER_MONTH = 365.0 / 7 / 12

    /**
     * @param hourlyWage 시급
     * @param weeklyHours 1주 소정근로시간
     */
    fun calculate(hourlyWage: Long, weeklyHours: Double, rates: RateTable): HourlyResult {
        val hours = weeklyHours.coerceAtLeast(0.0)
        // 주 15시간 이상 근무 시 주휴수당 발생, 40시간을 넘는 부분은 주휴시간 산정에서 제외
        val holidayHours = if (hours >= 15) minOf(hours, 40.0) / 40.0 * 8.0 else 0.0
        val base = Math.round(hourlyWage * hours)
        val holiday = Math.round(hourlyWage * holidayHours)
        // 월 소정근로시간 = (주 근로시간 + 주휴시간) × 365/7/12, 시간 단위 반올림 (주 40시간 → 209시간)
        val monthlyHours = Math.round((hours + holidayHours) * WEEKS_PER_MONTH).toDouble()
        return HourlyResult(
            weeklyBasePay = base,
            holidayHours = holidayHours,
            weeklyHolidayPay = holiday,
            weeklyTotal = base + holiday,
            monthlyTotal = Math.round(hourlyWage * monthlyHours),
            monthlyPaidHours = monthlyHours,
            belowMinimumWage = hourlyWage in 1 until rates.minimumWage,
        )
    }
}
