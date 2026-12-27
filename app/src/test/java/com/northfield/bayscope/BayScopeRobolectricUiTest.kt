package com.northfield.bayscope

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner



@RunWith(RobolectricTestRunner::class)
class BayScopeRobolectricUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartCommandDeckDecodesCodesAndSavesSession() {
        composeRule.onNodeWithTag("dtc_input_field").assertIsDisplayed()
        composeRule.onNodeWithTag("dtc_decoded_code").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("dtc_sample_P0300").performScrollTo().performClick()
        composeRule.onNodeWithText("Random / Multiple Cylinder Misfire Detected")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.onNodeWithTag("dtc_input_field").performScrollTo().performTextReplacement("C0035")
        composeRule.onNodeWithText("Left Front Wheel Speed Sensor Circuit")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule.onNodeWithTag("save_session_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("nav_log").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("C0035 • Left Front Wheel Speed Sensor Circuit")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("C0035 • Left Front Wheel Speed Sensor Circuit")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun bayAtlasSwitchesFluidLeakWheelAndSparkPlugMatcher() {
        composeRule.onNodeWithTag("nav_atlas").performClick()
        composeRule.onNodeWithTag("fluid_leak_wheel_canvas").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("leak_chip_coolant").performScrollTo().performClick()
        composeRule.onNodeWithTag("selected_fluid_title").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("atlas_mode_SPARK_PLUGS").performScrollTo().performClick()
        composeRule.onNodeWithTag("spark_plug_canvas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("plug_chip_oil_fouled").performScrollTo().performClick()
        composeRule.onNodeWithTag("selected_plug_title")
            .performScrollTo()
            .assertTextEquals("Wet Glossy Oil Fouling")
            .assertIsDisplayed()
    }

    @Test
    fun debugProPreviewUnlocksAiBayTriageOfflineFallback() {
        composeRule.onNodeWithTag("nav_triage").performClick()
        composeRule.onNodeWithTag("pro_preview_switch").performScrollTo().performClick()
        composeRule.onNodeWithText("BAYSCOPE PRO ACTIVE").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("run_ai_triage_btn").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithText("Triage Ready:", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("triage_result_card").performScrollTo().assertIsDisplayed()
    }
}
