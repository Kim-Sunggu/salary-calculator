package com.salarycalc.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class Tab(val title: String, val icon: String) {
    Salary("연봉 실수령액", "₩"),
    Hourly("시급·주휴수당", "⏱"),
    Severance("퇴직금", "📦"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(showAds: Boolean, initialTab: Tab = Tab.Salary) {
    var tabIndex by rememberSaveable { mutableIntStateOf(initialTab.ordinal) }
    val tab = Tab.entries[tabIndex]
    SalaryTheme {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(title = { Text(tab.title, fontWeight = FontWeight.Bold) })
            },
            bottomBar = {
                Column {
                    if (showAds) AdBanner()
                    NavigationBar {
                        Tab.entries.forEach { t ->
                            NavigationBarItem(
                                selected = t == tab,
                                onClick = { tabIndex = t.ordinal },
                                icon = { Text(t.icon, fontSize = 20.sp) },
                                label = { Text(t.title) },
                            )
                        }
                    }
                }
            },
        ) { padding ->
            val m = Modifier.fillMaxSize().padding(padding)
            when (tab) {
                Tab.Salary -> SalaryScreen(m)
                Tab.Hourly -> HourlyScreen(m)
                Tab.Severance -> SeveranceScreen(m)
            }
        }
    }
}
