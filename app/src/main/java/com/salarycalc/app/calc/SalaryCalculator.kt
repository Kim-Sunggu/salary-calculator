package com.salarycalc.app.calc

data class SalaryInput(
    /** 연봉 (원) */
    val annualSalary: Long,
    /** 월 비과세액 (식대 등, 원) */
    val monthlyNonTaxable: Long = 200_000,
    /** 공제대상가족 수 (본인 포함) */
    val family: Int = 1,
    /** 8~20세 자녀 수 */
    val children: Int = 0,
    /** 연봉에 퇴직금이 포함되어 있으면 13으로 나눈다 */
    val severanceIncluded: Boolean = false,
)

data class SalaryResult(
    val monthlyGross: Long,
    val pension: Long,
    val health: Long,
    val longTermCare: Long,
    val employment: Long,
    val incomeTax: Long,
    val localIncomeTax: Long,
) {
    val totalDeduction: Long get() = pension + health + longTermCare + employment + incomeTax + localIncomeTax
    val monthlyNet: Long get() = monthlyGross - totalDeduction
    val annualNet: Long get() = monthlyNet * 12
}

object SalaryCalculator {
    fun calculate(input: SalaryInput, rates: RateTable): SalaryResult {
        val months = if (input.severanceIncluded) 13 else 12
        val gross = input.annualSalary / months
        val nonTaxable = input.monthlyNonTaxable.coerceIn(0, gross)
        val taxable = gross - nonTaxable

        val pensionBase = (taxable / 1000 * 1000).coerceIn(rates.pensionBaseMin, rates.pensionBaseMax)
        val pension = if (taxable <= 0) 0 else pensionBase.timesRateFloor10(rates.pensionRate)
        val health = taxable.timesRateFloor10(rates.healthRate)
        val care = health.timesRateFloor10(rates.longTermCareRatio)
        val employment = taxable.timesRateFloor10(rates.employmentRate)
        val tax = IncomeTax.monthly(taxable, input.family, input.children, rates)
        val local = (tax / 10).floor10()

        return SalaryResult(gross, pension, health, care, employment, tax, local)
    }
}
