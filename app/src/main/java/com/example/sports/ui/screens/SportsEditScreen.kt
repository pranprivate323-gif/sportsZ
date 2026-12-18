package com.example.sports.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sports.model.*

@Composable
fun SportsManageScreen(
    settings: AppSettings,
    events: List<SportEvent>,
    onRenameSport: (SportCategory, String) -> Unit,
    onResetSportName: (SportCategory) -> Unit,
    onUpdateEvent: (SportEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingSport by remember { mutableStateOf<SportCategory?>(null) }
    var editingEvent by remember { mutableStateOf<SportEvent?>(null) }

    val sports = remember {
        SportCategory.entries.filter { it != SportCategory.All }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Sports Categories",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(sports, key = { it.name }) { category ->
            val currentName = category.displayLabel(settings.customSportNames)
            val isCustomized = settings.customSportNames.containsKey(category)

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = currentName
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentName,
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (isCustomized) {
                            Text(
                                text = "Default: ${category.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (isCustomized) {
                        IconButton(onClick = { onResetSportName(category) }) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset $currentName"
                            )
                        }
                    }
                    IconButton(onClick = { editingSport = category }) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit $currentName"
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Events",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(events, key = { it.id }) { event ->
            val sportName = event.category.displayLabel(settings.customSportNames)

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$sportName • ${event.league}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${event.teamA} ${event.scoreA} - ${event.scoreB} ${event.teamB}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${event.venue} • ${event.timeLabel} (${event.status})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { editingEvent = event }) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit ${event.title}"
                        )
                    }
                }
            }
        }
    }

    editingSport?.let { category ->
        EditSportDialog(
            currentName = category.displayLabel(settings.customSportNames),
            onDismiss = { editingSport = null },
            onSave = { newName ->
                onRenameSport(category, newName)
                editingSport = null
            }
        )
    }

    editingEvent?.let { event ->
        EditEventDialog(
            event = event,
            onDismiss = { editingEvent = null },
            onSave = { updated ->
                onUpdateEvent(updated)
                editingEvent = null
            }
        )
    }
}

@Composable
private fun EditSportDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember(currentName) { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Sport Name") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Sport Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name.trim()) },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun EditEventDialog(
    event: SportEvent,
    onDismiss: () -> Unit,
    onSave: (SportEvent) -> Unit
) {
    var title by remember(event.id) { mutableStateOf(event.title) }
    var teamA by remember(event.id) { mutableStateOf(event.teamA) }
    var teamB by remember(event.id) { mutableStateOf(event.teamB) }
    var scoreA by remember(event.id) { mutableStateOf(event.scoreA.toString()) }
    var scoreB by remember(event.id) { mutableStateOf(event.scoreB.toString()) }
    var venue by remember(event.id) { mutableStateOf(event.venue) }
    var timeLabel by remember(event.id) { mutableStateOf(event.timeLabel) }
    var status by remember(event.id) { mutableStateOf(event.status) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Event") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = teamA,
                        onValueChange = { teamA = it },
                        label = { Text("Team A") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = scoreA,
                        onValueChange = { scoreA = it.filter(Char::isDigit) },
                        label = { Text("Score A") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(90.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = teamB,
                        onValueChange = { teamB = it },
                        label = { Text("Team B") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = scoreB,
                        onValueChange = { scoreB = it.filter(Char::isDigit) },
                        label = { Text("Score B") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(90.dp)
                    )
                }
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("Venue") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = timeLabel,
                    onValueChange = { timeLabel = it },
                    label = { Text("Time") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EventStatus.entries.forEach { item ->
                        val selected = status == item
                        FilledTonalButton(
                            onClick = { status = item },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Text(item.name, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        event.copy(
                            title = title.trim(),
                            teamA = teamA.trim(),
                            teamB = teamB.trim(),
                            scoreA = scoreA.toIntOrNull() ?: event.scoreA,
                            scoreB = scoreB.toIntOrNull() ?: event.scoreB,
                            venue = venue.trim(),
                            timeLabel = timeLabel.trim(),
                            status = status
                        )
                    )
                },
                enabled = title.isNotBlank() && teamA.isNotBlank() && teamB.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
