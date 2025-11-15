package com.wizeline.placesproject

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class PlaceScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun addPlaceButton_isEnabled_whenPlaceInputIsEmpty() {
        val viewModel = FakeViewModel()
        composeTestRule.setContent {
            PlacesScreen(viewModel)
        }

        composeTestRule.onNodeWithTag("PlaceInput")
            .performTextInput("SomeText")

        composeTestRule.onNodeWithTag("PlaceInput")
            .assertTextContains("SomeText", substring = true)

        composeTestRule.onNodeWithTag("AddPlaceButton")
            .assertIsEnabled()
    }

    @Test
    fun addPlaceButton_isDisabled_whenPlaceInputIsEmpty() {
        val viewModel = FakeViewModel()
        composeTestRule.setContent {
            PlacesScreen(viewModel)
        }

        composeTestRule.onNodeWithTag("PlaceInput")
            .performTextInput("")

        composeTestRule.onNodeWithTag("PlaceInput")
            .assertTextContains("")

        composeTestRule.onNodeWithTag("AddPlaceButton")
            .assertIsNotEnabled()
    }
}