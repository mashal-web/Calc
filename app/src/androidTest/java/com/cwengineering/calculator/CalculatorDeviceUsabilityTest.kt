package com.cwengineering.calculator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.fetchSemanticsNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitForIdle
import androidx.compose.ui.test.onRoot
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class CalculatorDeviceUsabilityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun primaryControlsRemainInsideTheVisibleScreen() {
        composeRule.waitForIdle()
        val root = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        val controls = listOf(
            "Open calculation history",
            "Open appearance and calculator settings",
            "Degree mode. Switch to radians",
            "SHIFT",
            "□/□",
            "Ans",
            "7, secondary function π",
            "4, secondary function A",
            "1, secondary function D",
            "AC, secondary function OFF",
            "0, secondary function X",
            "EX, secondary function ≈"
        )

        controls.forEach { description ->
            val bounds = composeRule.onNodeWithContentDescription(description)
                .fetchSemanticsNode().boundsInRoot
            assertTrue(
                "$description is outside the visible calculator viewport: $bounds; viewport: $root",
                bounds.top >= root.top &&
                    bounds.bottom <= root.bottom &&
                    bounds.left >= root.left &&
                    bounds.right <= root.right
            )
        }
    }

    @Test
    fun historyDialogOpensAndClosesWithoutReplacingCalculator() {
        composeRule.onNodeWithContentDescription("Open calculation history").performClick()
        composeRule.onNodeWithText("Calculation history").assertIsDisplayed()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.onNodeWithText("CALVORA").assertIsDisplayed()
    }

    @Test
    fun angleModeCanBeChangedUsingItsAccessibleControl() {
        composeRule.onNodeWithContentDescription("Degree mode. Switch to radians").performClick()
        composeRule.onNodeWithContentDescription("Radian mode. Switch to degrees").assertIsDisplayed()
    }

    @Test
    fun keypadCanEnterAndEvaluateAnExpression() {
        composeRule.onNodeWithContentDescription("7, secondary function π").performClick()
        composeRule.onNodeWithContentDescription("8, secondary function e").performClick()
        composeRule.onNodeWithContentDescription("×").performClick()
        composeRule.onNodeWithContentDescription("2, secondary function E").performClick()
        composeRule.onNodeWithContentDescription("OK").performClick()
        composeRule.onNodeWithText("156").assertIsDisplayed()
    }
}
