package com.example.wordwise

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.wordwise", appContext.packageName)
    }
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun definitionCanBeShownAndHidden() {
        val definition = composeRule.onNodeWithText("Able to recover after difficulties.")

        composeRule.onNodeWithText("Start practice").performClick()

        composeRule.onNodeWithText("resilient").assertIsDisplayed()
        definition.assertDoesNotExist()

        composeRule.onNodeWithText("Show definition").performClick()
        definition.assertIsDisplayed()

        composeRule.onNodeWithText("Hide definition").performClick()
        definition.assertDoesNotExist()
        composeRule.onNodeWithText("Show definition").assertIsDisplayed()
    }

    @Test
    fun ratingADifficultWordUpdatesStatistics() {
        clickText("Statistics")
        composeRule.waitUntil(timeoutMillis = 5_000) {
            totalReviews() != null
        }
        val initialTotal = requireNotNull(totalReviews())

        Espresso.pressBack()
        clickText("Start practice")
        composeRule.onNodeWithText("resilient").assertIsDisplayed()
        clickText("Show definition")
        clickText("Hard")

        // The next card appears after the first rating has been saved.
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText("adapt"))
                .fetchSemanticsNodes().isNotEmpty()
        }

        Espresso.pressBack()
        clickText("Statistics")
        composeRule.waitUntil(timeoutMillis = 5_000) {
            totalReviews() == initialTotal + 1 &&
                    composeRule.onAllNodes(hasText("Practise resilient"))
                        .fetchSemanticsNodes().isNotEmpty()
        }

        clickText("Practise resilient")
        composeRule.onNodeWithText("resilient").assertIsDisplayed()
        clickText("Show definition")
        clickText("Good")

        // A successful targeted review returns to Statistics automatically.
        composeRule.waitUntil(timeoutMillis = 5_000) {
            totalReviews() == initialTotal + 2 &&
                    composeRule.onAllNodes(hasText("Practise resilient"))
                        .fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithText("Words to practise").assertIsDisplayed()
    }

    private fun clickText(label: String) {
        composeRule.onNodeWithText(label).performScrollTo().performClick()
    }

    private fun totalReviews(): Int? {
        val card = composeRule.onAllNodes(hasText("Total reviews"))
            .fetchSemanticsNodes()
            .singleOrNull() ?: return null

        return card.config[SemanticsProperties.Text]
            .firstNotNullOfOrNull { it.text.toIntOrNull() }
    }
}