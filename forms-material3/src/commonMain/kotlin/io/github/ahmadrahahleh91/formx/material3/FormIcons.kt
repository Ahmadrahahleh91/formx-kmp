package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/** Font-independent, platform-neutral vector icons. */
internal enum class FormGlyph(path: String, filled: Boolean = false) {
    ChevronDown("M6 9 L12 15 L18 9"),
    Search("M20 20 L15.5 15.5 M17 10 A7 7 0 1 1 3 10 A7 7 0 1 1 17 10 Z"),
    Calendar("M4 5 H20 V21 H4 Z M8 3 V7 M16 3 V7 M4 10 H20 M8 14 H10 M14 14 H16 M8 17 H10"),
    Clock("M21 12 A9 9 0 1 1 3 12 A9 9 0 1 1 21 12 Z M12 7 V12 L15 14"),
    Palette("M12 3 C6 3 3 7 3 12 C3 17 7 21 12 21 H13 C15 21 16 19 15 17 C14 15 15 14 17 14 H18 C21 14 22 11 20 7 C18 4 15 3 12 3 Z M7.5 10 H7.6 M10 6.8 H10.1 M15 6.8 H15.1 M18 10 H18.1"),
    Location("M20 10 C20 15 12 22 12 22 C12 22 4 15 4 10 A8 8 0 1 1 20 10 Z M15 10 A3 3 0 1 1 9 10 A3 3 0 1 1 15 10 Z"),
    Eye("M2 12 C6 5 18 5 22 12 C18 19 6 19 2 12 Z M15 12 A3 3 0 1 1 9 12 A3 3 0 1 1 15 12 Z"),
    EyeOff("M3 3 L21 21 M10 6.5 C15 5.5 19 8 22 12 C21 14 19 15.5 17 16.5 M14 17.5 C9 18.5 5 16 2 12 C3 10 5 8 7 7 M9 10 C8 13 11 16 14 14"),
    Plus("M12 5 V19 M5 12 H19"),
    Minus("M5 12 H19"),
    Star("M12 3 L14.8 8.8 L21.2 9.7 L16.6 14.2 L17.7 20.6 L12 17.6 L6.3 20.6 L7.4 14.2 L2.8 9.7 L9.2 8.8 Z"),
    StarFilled("M12 3 L14.8 8.8 L21.2 9.7 L16.6 14.2 L17.7 20.6 L12 17.6 L6.3 20.6 L7.4 14.2 L2.8 9.7 L9.2 8.8 Z", filled = true),
    ;

    val vector: ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = PathParser().parsePathString(path).toNodes(),
        fill = if (filled) SolidColor(Color.Black) else null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()
}

@Composable
internal fun FormIcon(
    glyph: FormGlyph,
    description: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Icon(imageVector = glyph.vector, contentDescription = description, modifier = modifier, tint = tint)
}
