package com.salarycalc.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.salarycalc.app.calc.SeveranceCalculator
import com.salarycalc.app.calc.SeveranceInput
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun SeveranceScreen(modifier: Modifier = Modifier, today: LocalDate = LocalDate.now()) {
    var join by rememberSaveable { mutableStateOf(today.minusYears(3).toString()) }
    var last by rememberSaveable { mutableStateOf(today.toString()) }
    var wages by rememberSaveable { mutableStateOf("9000000") }
    var bonus by rememberSaveable { mutableStateOf("") }
    var leavePay by rememberSaveable { mutableStateOf("") }

    val joinDate = LocalDate.parse(join)
    val lastDate = LocalDate.parse(last)
    val valid = !lastDate.isBefore(joinDate)
    val r = SeveranceCalculator.calculate(
        SeveranceInput(
            joinDate, if (valid) lastDate else joinDate,
            wages.toLongOrNull() ?: 0, bonus.toLongOrNull() ?: 0, leavePay.toLongOrNull() ?: 0,
        ),
    )

    Column(
        modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateButton("입사일", joinDate, Modifier.weight(1f)) { join = it.toString() }
            DateButton("마지막 근무일", lastDate, Modifier.weight(1f)) { last = it.toString() }
        }
        MoneyField("퇴직 전 3개월 급여 합계 (세전)", wages, { wages = it })
        MoneyField("연간 상여금 (선택)", bonus, { bonus = it })
        MoneyField("연차수당 (선택)", leavePay, { leavePay = it })

        ResultCard(
            title = "예상 퇴직금 (세전)",
            amount = r.severancePay,
            rows = listOf(
                "재직일수" to "${r.serviceDays}일",
                "1일 평균임금" to r.averageDailyWage.toLong().won(),
                "평균임금 산정기간" to "${r.periodDays}일",
            ),
            footnote = when {
                !valid -> "마지막 근무일이 입사일보다 빠릅니다."
                !r.eligible -> "재직기간이 1년 미만이면 퇴직금이 발생하지 않습니다."
                else -> "퇴직금 = 1일 평균임금 × 30일 × (재직일수 ÷ 365). 퇴직소득세 공제 전 금액입니다."
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateButton(label: String, date: LocalDate, modifier: Modifier, onPick: (LocalDate) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    OutlinedButton(onClick = { open = true }, modifier = modifier) {
        Column {
            Text(label)
            Text(date.toString())
        }
    }
    if (open) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    open = false
                }) { Text("확인") }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text("취소") } },
        ) { DatePicker(state) }
    }
}
