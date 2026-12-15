package io.github.ahmadrahahleh91.formx.catalog

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.ahmadrahahleh91.formx.catalog.pages.FormXCatalogApp
import org.junit.Rule
import org.junit.Test

class CatalogNavigationTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun opening_an_example_pushes_its_page_and_back_returns_home() {
        composeRule.setContent { MaterialTheme { FormXCatalogApp() } }

        composeRule.onNodeWithText("Sign in").performClick()
        composeRule.onNodeWithText("Sign in to the operations portal").assertExists()

        composeRule.onNodeWithContentDescription("Back to all examples").performClick()
        composeRule.onNodeWithText("Scenarios").assertExists()
    }

    @Test
    fun fully_custom_form_is_a_separate_navigation_destination() {
        composeRule.setContent { MaterialTheme { FormXCatalogApp() } }

        composeRule.onNodeWithText("Fully custom form").performClick()

        composeRule.onNodeWithText("Request details").assertExists()
        composeRule.onNodeWithText("Submit custom form").assertExists()
    }

    @Test
    fun select_and_multi_select_is_a_separate_navigation_destination() {
        composeRule.setContent { MaterialTheme { FormXCatalogApp() } }

        composeRule.onNodeWithText("Select and multi-select").performClick()

        composeRule.onNodeWithText("Project classification").assertExists()
    }
}
