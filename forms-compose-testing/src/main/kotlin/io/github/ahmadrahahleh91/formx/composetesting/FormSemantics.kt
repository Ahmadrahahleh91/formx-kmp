package io.github.ahmadrahahleh91.formx.composetesting

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText

/** Asserts the displayed value of a text field bound to a FormX Compose field. */
public fun SemanticsNodeInteraction.assertFormTextValue(
    expected: String
): SemanticsNodeInteraction = assertTextEquals(expected)

/** Asserts that this form-control node is enabled in the Compose semantics tree. */
public fun SemanticsNodeInteraction.assertFormEnabled(): SemanticsNodeInteraction =
    assertIsEnabled()

/** Finds an error presented with the given structured validation-error code. */
public fun ComposeContentTestRule.onFormError(code: String): SemanticsNodeInteraction =
    onNodeWithText(code)

/** Asserts that an error presentation includes a structured validation-error code. */
public fun SemanticsNodeInteraction.assertFormError(code: String): SemanticsNodeInteraction =
    assertTextContains(code)
