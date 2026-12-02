@file:OptIn(ExperimentalLayoutApi::class)

package com.expressivenotes.app.ui.components

import androidx.compose.foundation.ExperimentalLayoutApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.expressivenotes.app.data.Tag
import com.expressivenotes.app.ui.noteColors
import com.expressivenotes.app.ui.swatchShape

/**
 * Expressive color swatches: six cookie shapes, one per note color.
 * The selected color shows a check mark. Shared by the editor palette
 * sheet and the home bulk-color sheet.
 */
@Composable
fun ColorPickerContent(
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
    ) {
        repeat(6) { index ->
            val (container, onContainer) = noteColors(index)
            val shape = swatchShape(index)
            val isSelected = ((selected % 6) + 6) % 6 == index
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .graphicsLayer {
                        scaleX = if (isSelected) 1.15f else 1f
                        scaleY = if (isSelected) 1.15f else 1f
                    }
                    .clip(shape)
                    .background(container)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Selected color",
                        tint = onContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

/**
 * Tag picker shared by the editor tag sheet and the home bulk-tag sheet.
 * Tapping a chip assigns/removes it; a separate row deletes tags entirely
 * (with a confirmation handled by the caller); new tags are created inline.
 */
@Composable
fun TagPickerContent(
    tags: List<Tag>,
    assignedIds: Set<Long>,
    onToggle: (Long) -> Unit,
    onCreate: (String) -> Unit,
    onDelete: (Tag) -> Unit,
) {
    var newName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        Text("Tags", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))

        if (tags.isEmpty()) {
            Text(
                text = "No tags yet. Create your first one below.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                tags.forEach { tag ->
                    FilterChip(
                        selected = tag.id in assignedIds,
                        onClick = { onToggle(tag.id) },
                        label = { Text(tag.name) },
                        leadingIcon = {
                            val (container, _) = noteColors(tag.colorIndex)
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(swatchShape(tag.colorIndex))
                                    .background(container),
                            )
                        },
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("New tag name") },
                singleLine = true,
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    onCreate(newName)
                    newName = ""
                },
                enabled = newName.isNotBlank(),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create tag")
            }
        }

        if (tags.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Delete a tag",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                tags.forEach { tag ->
                    AssistChip(
                        onClick = { onDelete(tag) },
                        label = { Text(tag.name) },
                        trailingIcon = {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = "Delete tag ${tag.name}",
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                }
            }
        }
    }
}
