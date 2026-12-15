package io.github.ahmadrahahleh91.formx.catalog.screens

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
internal enum class CatalogGlyph(path: String, autoMirror: Boolean = false) {
    ChevronDown("M6 9 L12 15 L18 9"),
    ChevronRight("M9 6 L15 12 L9 18", autoMirror = true),
    Back("M19 12 H5 M12 19 L5 12 L12 5", autoMirror = true),
    Search("M20 20 L15.5 15.5 M17 10 A7 7 0 1 1 3 10 A7 7 0 1 1 17 10 Z"),
    Close("M6 6 L18 18 M18 6 L6 18"),
    Calendar("M4 5 H20 V21 H4 Z M8 3 V7 M16 3 V7 M4 10 H20 M8 14 H10 M14 14 H16 M8 17 H10"),
    Clock("M21 12 A9 9 0 1 1 3 12 A9 9 0 1 1 21 12 Z M12 7 V12 L15 14"),
    Palette("M12 3 C6 3 3 7 3 12 C3 17 7 21 12 21 H13 C15 21 16 19 15 17 C14 15 15 14 17 14 H18 C21 14 22 11 20 7 C18 4 15 3 12 3 Z M7.5 10 H7.6 M10 6.8 H10.1 M15 6.8 H15.1 M18 10 H18.1"),
    Location("M20 10 C20 15 12 22 12 22 C12 22 4 15 4 10 A8 8 0 1 1 20 10 Z M15 10 A3 3 0 1 1 9 10 A3 3 0 1 1 15 10 Z"),
    Eye("M2 12 C6 5 18 5 22 12 C18 19 6 19 2 12 Z M15 12 A3 3 0 1 1 9 12 A3 3 0 1 1 15 12 Z"),
    EyeOff("M3 3 L21 21 M10 6.5 C15 5.5 19 8 22 12 C21 14 19 15.5 17 16.5 M14 17.5 C9 18.5 5 16 2 12 C3 10 5 8 7 7 M9 10 C8 13 11 16 14 14"),
    Plus("M12 5 V19 M5 12 H19"),
    Minus("M5 12 H19"),
    Star("M12 3 L14.8 8.8 L21.2 9.7 L16.6 14.2 L17.7 20.6 L12 17.6 L6.3 20.6 L7.4 14.2 L2.8 9.7 L9.2 8.8 Z"),
    Text("M4 6 H20 M12 6 V19 M8 19 H16 M4 6 V9 M20 6 V9"),
    Person("M16 8 A4 4 0 1 1 8 8 A4 4 0 1 1 16 8 Z M4 21 V19 C4 15 8 14 12 14 C16 14 20 15 20 19 V21"),
    Lock("M5 10 H19 V21 H5 Z M8 10 V7 A4 4 0 1 1 16 7 V10 M12 14 V17"),
    Phone("M6 3 H10 L11 8 L8 10 C9 13 11 15 14 16 L16 13 L21 14 V18 C21 21 17 21 14 20 C8 18 4 13 3 7 C3 5 4 3 6 3 Z"),
    Money("M4 6 H20 V18 H4 Z M15 12 A3 3 0 1 1 9 12 A3 3 0 1 1 15 12 Z M6.5 12 H6.6 M17.5 12 H17.6"),
    Number("M10 3 L6 21 M18 3 L14 21 M4 9 H21 M3 15 H20"),
    CheckBox("M4 4 H20 V20 H4 Z M7 12 L10 15 L17 8"),
    Toggle("M8 6 H16 A6 6 0 1 1 16 18 H8 A6 6 0 1 1 8 6 Z M19 12 A3 3 0 1 1 13 12 A3 3 0 1 1 19 12 Z"),
    Radio("M21 12 A9 9 0 1 1 3 12 A9 9 0 1 1 21 12 Z M16 12 A4 4 0 1 1 8 12 A4 4 0 1 1 16 12 Z"),
    Segment("M3 7 H21 V17 H3 Z M12 7 V17"),
    List("M4 6 H6 M9 6 H20 M4 12 H6 M9 12 H20 M4 18 H6 M9 18 H20"),
    Slider("M3 12 H9 M15 12 H21 M15 12 A3 3 0 1 1 9 12 A3 3 0 1 1 15 12 Z"),
    Signature("M3 17 C7 4 12 3 10 12 C8 19 14 10 15 15 C16 19 19 12 21 15 M3 21 H21"),
    Attachment("M9 13 L15 7 A3 3 0 0 1 19 11 L11 19 A5 5 0 0 1 4 12 L13 3 M7 15 L15 7"),
    Document("M5 3 H15 L19 7 V21 H5 Z M15 3 V7 H19 M8 12 H16 M8 16 H16"),
    Code("M8 6 L2 12 L8 18 M16 6 L22 12 L16 18 M14 4 L10 20"),
    Shield("M12 3 L20 6 V12 C20 17 16 20 12 22 C8 20 4 17 4 12 V6 Z M8 12 L11 15 L16 10"),
    ;

    val vector: ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).addPath(
        pathData = PathParser().parsePathString(path).toNodes(),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()
}

@Composable
internal fun CatalogIcon(
    glyph: CatalogGlyph,
    description: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Icon(imageVector = glyph.vector, contentDescription = description, modifier = modifier, tint = tint)
}
