package com.salarycalc.app.calc

/**
 * 연도별 요율 설정. 매년 이 파일의 값만 갱신하면 앱 전체 계산에 반영된다.
 * 모든 요율은 근로자 부담분 기준.
 */
data class RateTable(
    val year: Int,
    /** 국민연금 근로자 부담률 */
    val pensionRate: Double,
    /** 국민연금 기준소득월액 하한/상한 (원) */
    val pensionBaseMin: Long,
    val pensionBaseMax: Long,
    /** 건강보험 근로자 부담률 */
    val healthRate: Double,
    /** 장기요양보험료율 (건강보험료 대비) */
    val longTermCareRatio: Double,
    /** 고용보험 근로자 부담률 */
    val employmentRate: Double,
    /** 최저시급 (원) */
    val minimumWage: Long,
    /** 근로소득 간이세액표 (resources/taxtable/<이름>.csv) */
    val taxTableName: String,
    /** 8~20세 자녀 공제액(간이세액표 비고 3): [1명, 2명, 3명 이상 추가 1명당] */
    val childCreditMonthly: Triple<Long, Long, Long>,
) {
    companion object {
        val Y2026 = RateTable(
            year = 2026,
            pensionRate = 0.0475,
            pensionBaseMin = 410_000,
            pensionBaseMax = 6_590_000,
            healthRate = 0.03595,
            longTermCareRatio = 0.1314,
            employmentRate = 0.009,
            minimumWage = 10_320,
            taxTableName = "2026",
            childCreditMonthly = Triple(20_830, 45_830, 33_330),
        )

        val Y2027 = RateTable(
            year = 2027,
            pensionRate = 0.05,
            pensionBaseMin = 410_000,
            pensionBaseMax = 6_590_000,
            healthRate = 0.03595,
            longTermCareRatio = 0.1390,
            employmentRate = 0.009,
            minimumWage = 10_700,
            taxTableName = "2026",
            childCreditMonthly = Triple(20_830, 45_830, 33_330),
        )

        val all: List<RateTable> = listOf(Y2026, Y2027)

        /** 해당 연도 요율. 없으면 그 이전 가장 최근 연도, 그래도 없으면 가장 오래된 표. */
        fun forYear(year: Int): RateTable =
            all.filter { it.year <= year }.maxByOrNull { it.year } ?: all.minBy { it.year }
    }
}

/** 10원 미만 절사 */
internal fun Long.floor10(): Long = this / 10 * 10
internal fun Double.floor10(): Long = (this.toLong()) / 10 * 10

/** 금액 × 요율을 부동소수점 오차 없이 계산한 뒤 10원 미만 절사 */
internal fun Long.timesRateFloor10(rate: Double): Long =
    java.math.BigDecimal.valueOf(this)
        .multiply(java.math.BigDecimal.valueOf(rate))
        .toLong()
        .floor10()
