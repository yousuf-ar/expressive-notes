@file:OptIn(ExperimentalMaterial3Api::class)

package com.expressivenotes.app.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.expressivenotes.app.ui.components.formatDateTime
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import android.text.format.DateFormat

/**
 * Reminder picker sheet: quick presets, a Material date picker and a
 * Material time picker, plus clearing an existing reminder.
 */
@Composable
fun ReminderSheet(
    current: Long,
    onSave: (Long) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pickedDate by remember { mutableStateOf<LocalDate?>(null) }
    var pickedHour by remember { mutableStateOf(-1) }
    var pickedMinute by remember { mutableStateOf(-1) }

    val timeState = rememberTimePickerState(
        initialHour = 9,
        initialMinute = 0,
        is24Hour = DateFormat.is24HourFormat(context),
    )

    val hour = if (pickedHour >= 0) pickedHour else timeState.hour
    val minute = if (pickedMinute >= 0) pickedMinute else timeState.minute
    val candidateMillis = pickedDate?.let { date ->
        composeReminderMillis(date, hour, minute)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
    ) {
        Text("Reminder", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))

        if (current > 0L) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AlarmOn, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatDateTime(current),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onClear) { Text("Clear") }
            }
            Spacer(Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AssistChip(
                onClick = { onSave(System.currentTimeMillis() + 3_600_000L) },
                label = { Text("In 1 hour") },
            )
            AssistChip(
                onClick = {
                    onSave(composeReminderMillis(LocalDate.now().plusDays(1), 8, 0))
                },
                label = { Text("Tomorrow 8 AM") },
            )
            AssistChip(
                onClick = {
                    onSave(composeReminderMillis(LocalDate.now().plusWeeks(1), 9, 0))
                },
                label = { Text("Next week") },
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.weight(1f),
            ) { Text("Pick date") }
            OutlinedButton(
                onClick = { showTimePicker = true },
                enabled = pickedDate != null,
                modifier = Modifier.weight(1f),
            ) { Text("Pick time") }
        }

        candidateMillis?.let { millis ->
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Alarm set for ${formatDateTime(millis)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                candidateMillis?.let(onSave)
            },
            enabled = candidateMillis != null,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Save reminder") }
        Spacer(Modifier.height(16.dp))
    }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = (pickedDate ?: LocalDate.now())
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let { millis ->
                            pickedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC).toLocalDate()
                        }
                        showDatePicker = false
                    },
                ) { Text("Next") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Pick time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    pickedHour = timeState.hour
                    pickedMinute = timeState.minute
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
        )
    }
}

/** Local date + wall-clock time -> epoch millis in the device zone. */
private fun composeReminderMillis(date: LocalDate, hour: Int, minute: Int): Long =
    date.atTime(hour, minute)
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
