package com.grow.application.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.grow.application.ui.viewmodel.AddPlantViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val locationOptions = listOf(
    "Grow Light" to "grow_light",
    "Sunny Window" to "sunny_window",
    "Shade" to "shade",
)

private val dateFormatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlantScreen(
    viewModel: AddPlantViewModel,
    modifier: Modifier = Modifier,
    onSaved: () -> Unit,
    onNavigateToCamera: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = uiState.sowDateMillis)

    LaunchedEffect(uiState.saveState) {
        if (uiState.saveState is AddPlantViewModel.SaveState.Success) onSaved()
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        viewModel.update { copy(sowDateMillis = millis) }
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Photo capture section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { onNavigateToCamera() },
            contentAlignment = Alignment.Center
        ) {
            if (uiState.photoUri != null) {
                AsyncImage(
                    model = File(uiState.photoUri!!),
                    contentDescription = "Plant photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Tap-to-retake overlay hint
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Retake", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelSmall)
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Take a photo", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        OutlinedTextField(
            value = uiState.nickname,
            onValueChange = { viewModel.update { copy(nickname = it) } },
            label = { Text("Nickname (optional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        OutlinedTextField(
            value = uiState.name,
            onValueChange = { viewModel.update { copy(name = it) } },
            label = { Text("Plant name *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = uiState.saveState is AddPlantViewModel.SaveState.Error && uiState.name.isBlank(),
            supportingText = if (uiState.saveState is AddPlantViewModel.SaveState.Error && uiState.name.isBlank()) {
                { Text("Plant name is required") }
            } else null,
        )

        OutlinedTextField(
            value = uiState.variety,
            onValueChange = { viewModel.update { copy(variety = it) } },
            label = { Text("Variety / Scientific name (optional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        OutlinedTextField(
            value = dateFormatter.format(Date(uiState.sowDateMillis)),
            onValueChange = {},
            label = { Text("Sow date") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            trailingIcon = {
                TextButton(onClick = { showDatePicker = true }) { Text("Change") }
            }
        )

        Text("Location")
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            locationOptions.forEachIndexed { index, (label, value) ->
                SegmentedButton(
                    selected = uiState.location == value,
                    onClick = { viewModel.update { copy(location = value) } },
                    shape = SegmentedButtonDefaults.itemShape(index, locationOptions.size),
                    label = { Text(label) },
                )
            }
        }

        OutlinedTextField(
            value = uiState.notes,
            onValueChange = { viewModel.update { copy(notes = it) } },
            label = { Text("Additional notes (optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = { viewModel.save() },
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState.canSave && uiState.saveState !is AddPlantViewModel.SaveState.Saving,
        ) {
            Text(if (uiState.saveState is AddPlantViewModel.SaveState.Saving) "Saving…" else "Save Plant")
        }

        if (uiState.saveState is AddPlantViewModel.SaveState.Error) {
            Text((uiState.saveState as AddPlantViewModel.SaveState.Error).message)
        }
    }
}
