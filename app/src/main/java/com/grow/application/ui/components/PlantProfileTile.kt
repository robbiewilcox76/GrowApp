package com.grow.application.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.grow.application.R
import java.io.File
import com.grow.application.ui.theme.GrowAppTheme

data class PlantProfileTileData(
    val id: String,
    val name: String,
    val species: String?,
    val imageUrl: String,
)

@Composable
fun PlantProfileTile(
    data: PlantProfileTileData,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val isPreview = LocalInspectionMode.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape    = MaterialTheme.shapes.large,
        onClick  = onClick,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = if (isPreview || data.imageUrl.isEmpty()) R.drawable.plant else File(data.imageUrl),
                fallback = painterResource(R.drawable.plant),
                contentDescription = data.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = data.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
            data.species?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
@PreviewLightDark
fun UserTile() {
    GrowAppTheme {
        Surface {
            PlantProfileTile(
                PlantProfileTileData(
                    id = "12345",
                    name = "Robbie",
                    species = "Tomato",
                    imageUrl = ""
                )
            )
        }
    }
}
