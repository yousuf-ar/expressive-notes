package com.expressivenotes.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * The six note color tags, derived from the active theme so cards always
 * harmonize with Dynamic Color on Android 12+ and with the static palette
 * on older devices. Used by both the list cards and the editor swatches.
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
