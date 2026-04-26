package com.grow.application.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.grow.application.R
import com.grow.application.data.local.entities.CareLogEntity
import com.grow.application.ui.viewmodel.InsightState
import com.grow.application.ui.viewmodel.PlantDetailViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PlantDetailScreen(
    viewModel: PlantDetailViewModel,
    modifier: Modifier = Modifier,
    onNavigateToCamera: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val photos by viewModel.photos.collectAsState()
    val careLogs by viewModel.careLogs.collectAsState()
    val latestInsight by viewModel.latestInsight.collectAsState()

    var showCareSheet by remember { mutableStateOf(false) }
    var showRefreshDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        uiState.plant?.let { plant ->
            HeroRow(plant)
            PhotoGallery(photos, onNavigateToCamera)
            ClaudeInsightsCard(
                insightState = uiState.insightState,
                latestInsight = latestInsight,
                onRefresh = { showRefreshDialog = true }
            )
            ActionButtonsRow(
                onLogCareClick = { showCareSheet = true },
                onNewPhotoClick = onNavigateToCamera
            )
            CareHistoryFeed(careLogs)
        }
    }

    if (showCareSheet) {
        CareLogBottomSheet(
            onDismiss = { showCareSheet = false },
            onSave = { action, notes ->
                viewModel.saveCareLog(action, notes)
                showCareSheet = false
            }
        )
    }

    if (showRefreshDialog) {
        RefreshInsightDialog(
            onDismiss = { showRefreshDialog = false },
            onConfirm = { notes ->
                viewModel.generateInsight(notes)
                showRefreshDialog = false
            }
        )
    }
}

@Composable
private fun HeroRow(plant: com.grow.application.data.local.entities.PlantEntity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = plant.id.let { emptyString -> "" },
            fallback = painterResource(R.drawable.plant),
            contentDescription = plant.name,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = plant.userNickname ?: plant.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (plant.scientificName.isNotEmpty()) {
                Text(
                    text = plant.scientificName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val locationFormatted = when (plant.location) {
                "grow_light" -> "🌱 Grow Light"
                "sunny_window" -> "☀️ Sunny Window"
                "shade" -> "🌑 Shade"
                else -> plant.location
            }
            Text(
                text = locationFormatted,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val sowDate = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(plant.datePlanted))
            Text(
                text = "🌱 Sown: $sowDate",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PhotoGallery(
    photos: List<com.grow.application.data.local.entities.PhotoEntity>,
    onAddPhoto: () -> Unit,
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 0.dp)
    ) {
        items(photos) { photo ->
            AsyncImage(
                model = File(photo.photoUri),
                contentDescription = "Plant photo",
                modifier = Modifier
                    .size(80.dp)
                    .clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop
            )
        }
        item {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { onAddPhoto() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add photo",
                    modifier = Modifier.size(32.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ClaudeInsightsCard(
    insightState: InsightState,
    latestInsight: com.grow.application.data.local.entities.ClaudeInsightEntity?,
    onRefresh: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🤖 Claude Insights",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = onRefresh) {
                    Text("Refresh")
                }
            }

            when (insightState) {
                InsightState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                    )
                }
                is InsightState.Error -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = insightState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = onRefresh) {
                            Text("Retry")
                        }
                    }
                }
                InsightState.Idle -> {
                    if (latestInsight != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            InsightRow(label = "💧", title = "Watering", content = latestInsight.watering)
                            InsightRow(label = "☀️", title = "Light", content = latestInsight.light)
                            Text(
                                text = latestInsight.feedback,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        Text(
                            text = "Generating insights…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightRow(label: String, title: String, content: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "$label $title",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = content,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ActionButtonsRow(
    onLogCareClick: () -> Unit,
    onNewPhotoClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onLogCareClick,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Text("Log Care")
        }
        OutlinedButton(
            onClick = onNewPhotoClick,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
        ) {
            Text("📷 New Photo")
        }
    }
}

@Composable
private fun CareHistoryFeed(careLogs: List<CareLogEntity>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Care History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (careLogs.isEmpty()) {
                Text(
                    text = "No care events yet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                careLogs.forEach { log ->
                    CareLogRow(log)
                }
            }
        }
    }
}

@Composable
private fun CareLogRow(log: CareLogEntity) {
    val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
    val date = dateFormat.format(Date(log.timestamp))
    val actionLabel = when (log.action) {
        "watered" -> "Watered"
        "checked_light" -> "Light check"
        "checked_health" -> "Health check"
        "note" -> "Note"
        else -> log.action
    }
    val actionIcon = when (log.action) {
        "watered" -> "💧"
        "checked_light" -> "☀️"
        "checked_health" -> "🏥"
        "note" -> "📝"
        else -> "•"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = actionIcon, style = MaterialTheme.typography.bodySmall)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "$date · $actionLabel", style = MaterialTheme.typography.bodySmall)
            if (log.notes != null) {
                Text(
                    text = log.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun CareLogBottomSheet(
    onDismiss: () -> Unit,
    onSave: (action: String, notes: String) -> Unit,
) {
    val careTypes = listOf("Watered", "Light Check", "Health Check", "Note")
    val careValues = listOf("watered", "checked_light", "checked_health", "note")
    var selectedIndex by remember { mutableStateOf(0) }
    var notes by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Log Care", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                careTypes.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedIndex == index,
                        onClick = { selectedIndex = index },
                        shape = SegmentedButtonDefaults.itemShape(index, careTypes.size),
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                minLines = 3
            )

            Button(
                onClick = { onSave(careValues[selectedIndex], notes) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}

@Composable
private fun RefreshInsightDialog(
    onDismiss: () -> Unit,
    onConfirm: (notes: String) -> Unit,
) {
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Refresh Insights") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Add optional notes to guide the analysis:")
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    placeholder = { Text("e.g., Leaves look droopy, moved to shadier spot") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(notes) }) {
                Text("Refresh")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
