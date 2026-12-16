package com.salarycalc.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi", application = android.app.Application::class)
class ScreenTest {
    @get:Rule val compose = createComposeRule()

    private fun shot(name: String) = compose.onRoot().captureRoboImage("screenshots/$name.png")

    @Test fun salaryScreen() {
        compose.setContent { AppRoot(showAds = false, initialTab = Tab.Salary) }
        shot("1_salary")
    }

    @Test fun salaryInputUpdatesResult() {
        compose.setContent { AppRoot(showAds = false, initialTab = Tab.Salary) }
        compose.onAllNodes(hasSetTextAction()).onFirst().performTextReplacement("50000000")
        compose.onNodeWithText("5,000만원").assertIsDisplayed()
        compose.onNodeWithText("4,166,666원").assertExists() // 월 세전 급여 = 5천만 / 12
        shot("1b_salary_50m")
    }

    @Test fun hourlyScreen() {
        compose.setContent { AppRoot(showAds = false, initialTab = Tab.Hourly) }
        shot("2_hourly")
    }

    @Test fun hourlyUnder15Hours() {
        compose.setContent { AppRoot(showAds = false, initialTab = Tab.Hourly) }
        compose.onAllNodes(hasSetTextAction())[1].performTextReplacement("14")
        compose.onNode(hasText("15시간 미만", substring = true)).assertExists()
    }

    @Test fun severanceScreen() {
        compose.setContent { AppRoot(showAds = false, initialTab = Tab.Severance) }
        shot("3_severance")
    }

    @Test fun tabNavigation() {
        compose.setContent { AppRoot(showAds = false) }
        compose.onNodeWithText("퇴직금").performClick()
        compose.onNodeWithText("예상 퇴직금 (세전)").assertExists()
    }
}
