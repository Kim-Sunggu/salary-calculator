package com.salarycalc.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.salarycalc.app.calc.RateTable
import com.salarycalc.app.calc.SalaryCalculator
import com.salarycalc.app.calc.SalaryInput
import java.time.Year
import java.util.Locale

@Composable
fun SalaryScreen(modifier: Modifier = Modifier) {
    var year by rememberSaveable { mutableIntStateOf(RateTable.forYear(Year.now().value).year) }
    var monthlyMode by rememberSaveable { mutableStateOf(false) }
    var amount by rememberSaveable { mutableStateOf("36000000") }
    var nonTaxable by rememberSaveable { mutableStateOf("200000") }
    var family by rememberSaveable { mutableIntStateOf(1) }
    var children by rememberSaveable { mutableIntStateOf(0) }
    var severanceIncluded by rememberSaveable { mutableStateOf(false) }

    val rates = RateTable.forYear(year)
    val raw = amount.toLongOrNull() ?: 0
    val annual = if (monthlyMode) raw * 12 else raw
    val result = SalaryCalculator.calculate(
        SalaryInput(annual, nonTaxable.toLongOrNull() ?: 0, family, children, severanceIncluded && !monthlyMode),
        rates,
    )

    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RateTable.all.forEach { t ->
                FilterChip(selected = t.year == year, onClick = { year = t.year }, label = { Text("${t.year}년 기준") })
            }
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("연봉", "월급").forEachIndexed { i, label ->
                SegmentedButton(
                    selected = monthlyMode == (i == 1),
                    onClick = {
                        if (monthlyMode != (i == 1)) {
                            // 모드 전환 시 금액도 환산
                            amount = if (i == 1) (raw / 12).toString() else (raw * 12).toString()
                            monthlyMode = i == 1
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(i, 2),
                ) { Text(label) }
            }
        }
        MoneyField(if (monthlyMode) "월급 (세전)" else "연봉 (세전)", amount, { amount = it })
        MoneyField("월 비과세액 (식대 등)", nonTaxable, { nonTaxable = it })
        Stepper("부양가족 수 (본인 포함)", family, { family = it; if (children > it - 1) children = it - 1 }, 1, 11)
        Stepper("8~20세 자녀 수", children, { children = it }, 0, (family - 1).coerceAtLeast(0))
        if (!monthlyMode) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("퇴직금 포함 연봉 (13분할)", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Switch(severanceIncluded, { severanceIncluded = it })
            }
        }

        ResultCard(
            title = "월 예상 실수령액",
            amount = result.monthlyNet,
            rows = listOf(
                "월 세전 급여" to result.monthlyGross.won(),
                "국민연금 (${pct(rates.pensionRate)})" to "-" + result.pension.won(),
                "건강보험 (${pct(rates.healthRate)})" to "-" + result.health.won(),
                "장기요양보험" to "-" + result.longTermCare.won(),
                "고용보험 (${pct(rates.employmentRate)})" to "-" + result.employment.won(),
                "소득세" to "-" + result.incomeTax.won(),
                "지방소득세" to "-" + result.localIncomeTax.won(),
                "공제 합계" to "-" + result.totalDeduction.won(),
                "연 실수령액 (예상)" to result.annualNet.won(),
            ),
            footnote = "소득세는 국세청 근로소득 간이세액표(${rates.taxTableName}년 개정) 기준이며, " +
                "실제 급여명세서와 회사 정책·연말정산에 따라 차이가 있을 수 있습니다.",
        )
    }
}

private fun pct(rate: Double): String = String.format(Locale.KOREA, "%.3f", rate * 100).trimEnd('0').trimEnd('.') + "%"
