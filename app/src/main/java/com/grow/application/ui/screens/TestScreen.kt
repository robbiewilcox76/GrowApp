package com.grow.application.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.grow.application.data.local.dao.PlantDao
import com.grow.application.data.local.entities.PlantEntity
import com.grow.application.data.remote.claude.ClaudeVisionService
import com.grow.application.util.FileUtil
import java.io.File
import java.util.UUID

@Composable
fun TestScreen(plantDao: PlantDao, claudeVisionService: ClaudeVisionService? = null) {
    val plants = plantDao.getAllPlants().collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val apiTestResult = remember { mutableStateOf<String?>(null) }
    val isApiLoading = remember { mutableStateOf(false) }
    val showCamera = remember { mutableStateOf(false) }

    if (showCamera.value) {
        CameraScreen(onPhotoCapture = { photoFile ->
            showCamera.value = false
            if (claudeVisionService != null) {
                isApiLoading.value = true
                scope.launch(Dispatchers.IO) {
                    try {
                        val result = claudeVisionService.identifyPlant(photoFile)
                        apiTestResult.value = "✓ ${result.scientificName}\nConfidence: ${result.confidence}\nVarieties: ${result.likelyVarieties.joinToString(", ")}"
                    } catch (e: Exception) {
                        apiTestResult.value = "Error: ${e.message}"
                    } finally {
                        isApiLoading.value = false
                    }
                }
            }
        })
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (claudeVisionService != null) {
                Button(
                    onClick = {
                        isApiLoading.value = true
                        scope.launch(Dispatchers.IO) {
                            try {
                                val result =
                                    claudeVisionService.identifyPlant(File("/data/local/tmp/IMG_9015.jpg"))
                                apiTestResult.value =
                                    "✓ Claude Vision\n${result.scientificName}\nConfidence: ${result.confidence}\nCommon: ${result.commonNames.firstOrNull() ?: "N/A"}"
                            } catch (e: Exception) {
                                apiTestResult.value = "Error: ${e.message}"
                            } finally {
                                isApiLoading.value = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    enabled = !isApiLoading.value
                ) {
                    Text(if (isApiLoading.value) "Testing..." else "Test Claude Vision")
                }
            }
        }
    }
}
