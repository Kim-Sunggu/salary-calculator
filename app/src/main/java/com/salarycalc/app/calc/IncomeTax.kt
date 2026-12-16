package com.salarycalc.app.calc

/**
 * 근로소득 간이세액표(소득세법 시행령 별표2) 기준 월 원천징수 소득세.
 * 표 데이터는 법령 원문에서 추출한 CSV이며, 1,000만원 초과 구간은 별표의 계산식을 따른다.
 */
object IncomeTax {
    private const val MAX_FAMILY = 11
    private const val TABLE_LIMIT = 10_000_000L

    /** 월급여 1,000만원인 경우의 세액 (공제대상가족 1~11명) */
    private val at10M = longArrayOf(
        1_507_400, 1_431_570, 1_200_840, 1_170_840, 1_140_840, 1_110_840,
        1_080_840, 1_050_840, 1_020_840, 990_840, 960_840,
    )

    private class Row(val lower: Long, val upper: Long, val taxes: LongArray)

    private val cache = mutableMapOf<String, List<Row>>()

    private fun table(name: String): List<Row> = synchronized(cache) {
        cache.getOrPut(name) {
            val stream = IncomeTax::class.java.getResourceAsStream("/taxtable/$name.csv")
                ?: error("세액표 리소스 없음: $name")
            stream.bufferedReader().useLines { lines ->
                lines.filter { it.isNotBlank() }.map { line ->
                    val v = line.split(',').map { it.trim().toLong() }
                    Row(v[0], v[1], v.subList(2, 2 + MAX_FAMILY).toLongArray())
                }.toList()
            }
        }
    }

    /** 공제대상가족 1~11명 기준 표 세액 (자녀 공제 전) */
    private fun baseTax(monthlyTaxable: Long, family: Int, rates: RateTable): Long {
        val idx = family - 1
        if (monthlyTaxable > TABLE_LIMIT) {
            val base = at10M[idx]
            val m = monthlyTaxable.toDouble()
            val extra = when {
                m <= 14_000_000 -> (m - 10_000_000) * 0.98 * 0.35 + 25_000
                m <= 28_000_000 -> 1_397_000 + (m - 14_000_000) * 0.98 * 0.38
                m <= 30_000_000 -> 6_610_600 + (m - 28_000_000) * 0.98 * 0.40
                m <= 45_000_000 -> 7_394_600 + (m - 30_000_000) * 0.40
                m <= 87_000_000 -> 13_394_600 + (m - 45_000_000) * 0.42
                else -> 31_034_600 + (m - 87_000_000) * 0.45
            }
            return (base + extra).floor10()
        }
        if (monthlyTaxable == TABLE_LIMIT) return at10M[idx]
        val rows = table(rates.taxTableName)
        val row = rows.firstOrNull { monthlyTaxable >= it.lower && monthlyTaxable < it.upper }
            ?: return 0 // 표 최저 구간 미만
        return row.taxes[idx]
    }

    /** 가족 수에 따른 세액 (11명 초과 규칙 포함, 자녀 공제 전) */
    fun tableTax(monthlyTaxable: Long, family: Int, rates: RateTable): Long {
        val fam = family.coerceAtLeast(1)
        if (fam <= MAX_FAMILY) return baseTax(monthlyTaxable, fam, rates)
        val t11 = baseTax(monthlyTaxable, 11, rates)
        val t10 = baseTax(monthlyTaxable, 10, rates)
        return maxOf(0, t11 - (t10 - t11) * (fam - MAX_FAMILY))
    }

    /**
     * 월 원천징수 소득세.
     * @param monthlyTaxable 비과세를 제외한 월 급여
     * @param family 공제대상가족 수 (본인 포함)
     * @param children 공제대상가족 중 8세 이상 20세 이하 자녀 수
     */
    fun monthly(monthlyTaxable: Long, family: Int, children: Int, rates: RateTable): Long {
        val fam = family.coerceAtLeast(1)
        val kids = children.coerceIn(0, fam - 1)
        return maxOf(0, tableTax(monthlyTaxable, fam, rates) - childCredit(kids, rates))
    }

    fun childCredit(children: Int, rates: RateTable): Long {
        val (one, two, perExtra) = rates.childCreditMonthly
        return when {
            children <= 0 -> 0
            children == 1 -> one
            children == 2 -> two
            else -> two + perExtra * (children - 2)
        }
    }
}
