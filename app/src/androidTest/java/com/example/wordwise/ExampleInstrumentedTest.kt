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
}