package com.salarycalc.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.salarycalc.app.calc.HourlyCalculator
import com.salarycalc.app.calc.RateTable
import java.time.Year

@Composable
fun HourlyScreen(modifier: Modifier = Modifier) {
    val rates = RateTable.forYear(Year.now().value)
    var wage by rememberSaveable { mutableStateOf(rates.minimumWage.toString()) }
    var hours by rememberSaveable { mutableStateOf("40") }

    val r = HourlyCalculator.calculate(wage.toLongOrNull() ?: 0, hours.toDoubleOrNull() ?: 0.0, rates)

    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MoneyField("시급", wage, { wage = it }, showKoreanUnit = false)
        AssistChip(
            onClick = { wage = rates.minimumWage.toString() },
            label = { Text("${rates.year}년 최저시급 ${rates.minimumWage.won()} 적용") },
        )
        if (r.belowMinimumWage) {
            Text(
                "입력한 시급이 ${rates.year}년 최저시급(${rates.minimumWage.won()})보다 낮습니다.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        DecimalField("1주 근무시간", hours, { hours = it }, "시간")

        ResultCard(
            title = "월 예상 급여 (주휴수당 포함, 세전)",
            amount = r.monthlyTotal,
            rows = listOf(
                "주휴시간" to r.holidayHours.hours(),
                "주휴수당 (1주)" to r.weeklyHolidayPay.won(),
                "주급 (근무 + 주휴)" to r.weeklyTotal.won(),
                "월 유급시간" to r.monthlyPaidHours.hours(),
            ),
            footnote = if (r.holidayHours == 0.0)
                "1주 소정근로시간이 15시간 미만이면 주휴수당이 발생하지 않습니다."
            else
                "1주 소정근로일을 개근한 경우에 주휴수당이 지급됩니다. 월 급여는 1개월 평균 4.345주 기준입니다.",
        )
    }
}
