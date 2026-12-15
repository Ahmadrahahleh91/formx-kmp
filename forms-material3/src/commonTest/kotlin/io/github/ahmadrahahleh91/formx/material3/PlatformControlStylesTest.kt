package io.github.ahmadrahahleh91.formx.material3

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

internal class PlatformControlStylesTest {
    @Test
    fun allFourAppleDatePickerStylesArePubliclyAvailable() {
        assertEquals(
            listOf("Automatic", "Compact", "Inline", "Wheels"),
            FormAppleDatePickerStyle.entries.map { it.name },
        )
    }

    @Test
    fun compactAndAutomaticAreDirectNativeControls() {
        assertTrue(FormAppleDatePickerStyle.Compact.isDirectNativeStyle())
        assertTrue(FormAppleDatePickerStyle.Automatic.isDirectNativeStyle())
        assertFalse(FormAppleDatePickerStyle.Inline.isDirectNativeStyle())
        assertFalse(FormAppleDatePickerStyle.Wheels.isDirectNativeStyle())
    }

    @Test
    fun timeOnlyInlineFallsBackToWheelsInTheLibrary() {
        assertEquals(FormAppleDatePickerStyle.Wheels, appleTimePickerStyle(FormAppleDatePickerStyle.Inline))
        FormAppleDatePickerStyle.entries.filter { it != FormAppleDatePickerStyle.Inline }.forEach {
            assertEquals(it, appleTimePickerStyle(it))
        }
    }

    @Test
    fun renderersCanBeSelectedWithoutDependingOnThePlatform() {
        assertEquals(listOf("Material", "Platform"), FormControlStyle.entries.map { it.name })
    }
}
