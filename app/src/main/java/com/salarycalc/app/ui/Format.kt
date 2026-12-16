package com.salarycalc.app.ui

import java.text.NumberFormat
import java.util.Locale

private val nf = NumberFormat.getNumberInstance(Locale.KOREA)

fun Long.won(): String = nf.format(this) + "원"

fun Double.hours(): String =
    if (this % 1.0 == 0.0) "${this.toLong()}시간" else String.format(Locale.KOREA, "%.1f시간", this)

/** 36000000 → "3,600만원", 123456789 → "1억 2,345만원" */
fun Long.koreanUnit(): String {
    if (this <= 0) return ""
    val eok = this / 100_000_000
    val man = (this % 100_000_000) / 10_000
    val rest = this % 10_000
    return buildList {
        if (eok > 0) add("${nf.format(eok)}억")
        if (man > 0) add("${nf.format(man)}만")
        if (rest > 0 && eok == 0L) add(nf.format(rest))
    }.joinToString(" ") + "원"
}
