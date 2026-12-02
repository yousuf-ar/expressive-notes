@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.expressivenotes.app.ui

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

/**
 * The six note color tags, derived from the active theme so cards always
 * harmonize with Dynamic Color on Android 12+ and with the static palette
 * on older devices. Used by the note cards, editor swatches and tag dots.
 */
@Composable
fun noteColors(index: Int): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (((index % 6) + 6) % 6) {
        1 -> scheme.primaryContainer to scheme.onPrimaryContainer
        2 -> scheme.secondaryContainer to scheme.onSecondaryContainer
        3 -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        4 -> scheme.errorContainer to scheme.onErrorContainer
        5 -> scheme.surfaceContainerHighest to scheme.onSurface
        else -> scheme.surfaceContainerLow to scheme.onSurface
    }
}

/**
 * The six expressive shapes used as color swatches — each color index gets
 * its own cookie from the Material shape library (shape morphing + color).
 */
@Composable
fun swatchShape(index: Int): Shape = when (((index % 6) + 6) % 6) {
    1 -> MaterialShapes.Cookie6Sided
    2 -> MaterialShapes.Cookie12Sided
    3 -> MaterialShapes.Flower
    4 -> MaterialShapes.Sunny
    5 -> MaterialShapes.Clover8Leaf
    else -> MaterialShapes.Square
}.toShape()
