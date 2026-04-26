package com.grow.application.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.grow.application.R
import com.grow.application.ui.components.PlantProfileTile
import com.grow.application.ui.components.PlantProfileTileData
import com.grow.application.ui.theme.GrowAppTheme

@Composable
fun PlantListScreen(
    data: List<PlantProfileTileData>,
    modifier: Modifier = Modifier,
    onPlantClick: (plantId: String) -> Unit = {},
) {
    if (data.isEmpty()) {
        PlantListEmptyState(modifier = modifier.fillMaxSize())
    } else {
        LazyVerticalGrid(
            modifier = modifier.padding(8.dp),
            columns = GridCells.Fixed(3)
        ) {
            items(data.size) { item ->
                PlantProfileTile(
                    data[item],
                    Modifier.padding(8.dp)
                ) {
                    onPlantClick(data[item].id)
                }
            }
        }
    }
}

@Composable
private fun PlantListEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.plant),
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant)
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Your garden is empty",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Tap + to add your first plant",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
@PreviewLightDark
fun PlantListScreenPreview() {
    val testData = listOf(
        PlantProfileTileData(id = "1", name = "Robbie", species = "Early Prince Cucumber", imageUrl = ""),
        PlantProfileTileData(id = "2", name = "Larry", species = "Tondino Marremato Tomato", imageUrl = ""),
        PlantProfileTileData(id = "3", name = "Valerie", species = "Thai Chili Pepper", imageUrl = ""),
        PlantProfileTileData(id = "4", name = "Jack", species = "H-19 Little Leaf Cucumber", imageUrl = ""),
        PlantProfileTileData(id = "5", name = "Peter", species = "Bell Pepper", imageUrl = ""),
        PlantProfileTileData(id = "6", name = "Peter", species = "Bell Pepper", imageUrl = ""),
    )
    GrowAppTheme {
        Surface {
            PlantListScreen(testData)
        }
    }
}

@Composable
@PreviewLightDark
fun PlantListEmptyPreview() {
    GrowAppTheme {
        Surface {
            PlantListScreen(emptyList())
        }
    }
}
