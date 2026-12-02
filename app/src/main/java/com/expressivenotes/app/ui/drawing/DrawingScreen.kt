@file:OptIn(ExperimentalMaterial3Api::class)

package com.expressivenotes.app.ui.drawing

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.expressivenotes.app.data.Attachments
import com.expressivenotes.app.ui.editor.EditorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** One committed stroke: fixed color/width and its captured points. */
private class StrokeData(val color: Color, val width: Float) {
    val points = mutableListOf<Offset>()
}

/** Fixed ink palette that stays readable on every note color and theme. */
private val inkColors = listOf(
    Color(0xFF202124),
    Color(0xFFFFFFFF),
    Color(0xFFB0472A),
    Color(0xFF1A73E8),
    Color(0xFF188038),
    Color(0xFFF9AB00),
)

private val strokeWidths = listOf(4f, 8f, 16f)

/**
 * Full-screen freehand drawing pad. Strokes render on a Compose canvas live
 * and are rasterized to a PNG attachment when saved. Cancelling discards the
 * target note if it was brand-new and empty.
 */
@Composable
fun DrawingScreen(
    noteId: Long,
    onDone: (saved: Boolean) -> Unit,
) {
    val viewModel: EditorViewModel = viewModel(
        key = "drawing-$noteId",
        factory = EditorViewModel.Factory(noteId, false),
    )
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strokes = remember { mutableStateListOf<StrokeData>() }
    val currentPoints = remember { mutableStateListOf<Offset>() }
    var inkColor by remember { mutableStateOf(inkColors.first()) }
    var strokeIndex by remember { mutableStateOf(1) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    fun cancel() {
        scope.launch { viewModel.discardIfEmpty() }
        onDone(false)
    }

    fun save() {
        scope.launch {
            val fileName = saveDrawing(
                strokes = strokes.toList(),
                currentPoints = currentPoints.toList(),
                color = inkColor,
                width = strokeWidths[strokeIndex],
                size = canvasSize,
                context = context,
            )
            if (fileName != null) {
                viewModel.addDrawing(fileName)
                onDone(true)
            } else {
                // Saving failed: don't leave an empty note behind.
                viewModel.discardIfEmpty()
                onDone(false)
            }
        }
    }

    BackHandler { cancel() }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Draw") },
            navigationIcon = {
                IconButton(onClick = ::cancel) {
                    Icon(Icons.Filled.Close, contentDescription = "Discard drawing")
                }
            },
            actions = {
                IconButton(
                    onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                    enabled = strokes.isNotEmpty() || currentPoints.isNotEmpty(),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo stroke")
                }
                IconButton(
                    onClick = {
                        strokes.clear()
                        currentPoints.clear()
                    },
                    enabled = strokes.isNotEmpty() || currentPoints.isNotEmpty(),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Clear canvas")
                }
                IconButton(
                    onClick = ::save,
                    enabled = (strokes.isNotEmpty() || currentPoints.isNotEmpty()) &&
                        canvasSize.width > 0,
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Save drawing")
                }
            },
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        MaterialTheme.shapes.extraLarge,
                    )
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints.clear()
                                currentPoints.add(offset)
                            },
                            onDragEnd = {
                                if (currentPoints.size > 1) {
                                    val stroke = StrokeData(inkColor, strokeWidths[strokeIndex])
                                    stroke.points.addAll(currentPoints)
                                    strokes.add(stroke)
                                }
                                currentPoints.clear()
                            },
                            onDragCancel = { currentPoints.clear() },
                            onDragChange = { change, _ ->
                                change.consume()
                                currentPoints.add(change.position)
                            },
                        )
                    },
            ) {
                strokes.forEach { stroke ->
                    drawStroke(stroke.color, stroke.width, stroke.points)
                }
                if (currentPoints.isNotEmpty()) {
                    drawStroke(inkColor, strokeWidths[strokeIndex], currentPoints)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            inkColors.forEach { color ->
                val selected = inkColor == color
                Box(
                    modifier = Modifier
                        .size(if (selected) 36.dp else 30.dp)
                        .clip(CircleShape)
                        .background(color)
                        .then(
                            if (selected) {
                                Modifier.border(
                                    2.dp,
                                    MaterialTheme.colorScheme.primary,
                                    CircleShape,
                                )
                            } else {
                                Modifier
                            },
                        )
                        .clickable { inkColor = color },
                )
            }
            Spacer(Modifier.width(8.dp))
            strokeWidths.forEachIndexed { index, width ->
                FilledIconButton(
                    onClick = { strokeIndex = index },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (strokeIndex == index) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                    ),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(
                        Modifier
                            .size(width.dp)
                            .background(
                                MaterialTheme.colorScheme.onSurface,
                                CircleShape,
                            ),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawStroke(
    color: Color,
    width: Float,
    points: List<Offset>,
) {
    if (points.size < 2) {
        if (points.size == 1) {
            drawCircle(
                color = color,
                radius = width / 2f,
                center = points.first(),
            )
        }
        return
    }
    val path = Path()
    path.moveTo(points.first().x, points.first().y)
    for (i in 1 until points.size) {
        path.lineTo(points[i].x, points[i].y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

/** Rasterizes the strokes to a PNG file in the attachments directory. */
private suspend fun saveDrawing(
    strokes: List<StrokeData>,
    currentPoints: List<Offset>,
    color: Color,
    width: Float,
    size: IntSize,
    context: Context,
): String? = withContext(Dispatchers.IO) {
    if (size.width <= 0 || size.height <= 0) return@withContext null

    val allStrokes = strokes.toMutableList()
    if (currentPoints.size > 1) {
        val pending = StrokeData(color, width)
        pending.points.addAll(currentPoints)
        allStrokes.add(pending)
    }
    if (allStrokes.isEmpty()) return@withContext null

    val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    val paint = android.graphics.Paint().apply {
        style = android.graphics.Paint.Style.STROKE
        strokeCap = android.graphics.Paint.Cap.ROUND
        strokeJoin = android.graphics.Paint.Join.ROUND
        isAntiAlias = true
    }

    allStrokes.forEach { stroke ->
        paint.color = stroke.color.toArgb()
        paint.strokeWidth = stroke.width
        val path = android.graphics.Path()
        stroke.points.forEachIndexed { index, point ->
            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        canvas.drawPath(path, paint)
    }

    val file = Attachments.newImageFile(context)
    val saved = runCatching {
        file.outputStream().use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }
        file.name
    }.getOrNull()
    bitmap.recycle()
    saved
}
