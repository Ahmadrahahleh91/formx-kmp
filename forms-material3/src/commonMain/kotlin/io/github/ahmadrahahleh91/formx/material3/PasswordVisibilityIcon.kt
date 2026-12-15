package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.runtime.Composable

@Composable
internal fun PasswordVisibilityIcon(visible: Boolean, description: String) {
    FormIcon(if (visible) FormGlyph.EyeOff else FormGlyph.Eye, description)
}
