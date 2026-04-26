package com.grow.application.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.grow.application.data.local.dao.CareLogDao
import com.grow.application.data.local.dao.ClaudeInsightDao
import com.grow.application.data.local.dao.PhotoDao
import com.grow.application.data.local.dao.PlantDao
import com.grow.application.data.local.entities.CareLogEntity
import com.grow.application.data.local.entities.ClaudeInsightEntity
import com.grow.application.data.local.entities.PhotoEntity
import com.grow.application.data.local.entities.PlantEntity
import com.grow.application.data.remote.claude.ClaudeVisionService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

data class PlantDetailUiState(
    val plant: PlantEntity? = null,
    val insightState: InsightState = InsightState.Idle,
)

sealed interface InsightState {
    object Idle : InsightState
    object Loading : InsightState
    data class Error(val message: String) : InsightState
}

class PlantDetailViewModel(
    private val plantId: String,
    private val plantDao: PlantDao,
    private val photoDao: PhotoDao,
    private val careLogDao: CareLogDao,
    private val claudeInsightDao: ClaudeInsightDao,
    private val claudeVisionService: ClaudeVisionService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlantDetailUiState())
    val uiState: StateFlow<PlantDetailUiState> = _uiState

    val photos: StateFlow<List<PhotoEntity>> = photoDao
        .getPhotosForPlant(plantId)
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), emptyList())

    val careLogs: StateFlow<List<CareLogEntity>> = careLogDao
        .getCareLogsForPlant(plantId)
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), emptyList())

    val latestInsight: StateFlow<ClaudeInsightEntity?> = claudeInsightDao
        .getLatestForPlant(plantId)
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            val plant = plantDao.getPlantById(plantId)
            _uiState.value = _uiState.value.copy(plant = plant)
        }
    }

    fun generateInsight(userNotes: String = "") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(insightState = InsightState.Loading)
            try {
                val plant = _uiState.value.plant ?: return@launch
                val latestPhoto = photos.value.firstOrNull()
                val insight = claudeVisionService.analyzePlant(
                    plantName = plant.userNickname ?: plant.name,
                    scientificName = plant.scientificName,
                    location = plant.location,
                    sowDateMillis = plant.datePlanted,
                    careHistory = careLogs.value.take(10).map { formatCareLogLine(it) },
                    photoFile = latestPhoto?.photoUri?.let { File(it) },
                    userNotes = userNotes
                )
                claudeInsightDao.insertInsight(
                    ClaudeInsightEntity(
                        id = UUID.randomUUID().toString(),
                        plantId = plantId,
                        watering = insight.watering,
                        light = insight.light,
                        feedback = insight.feedback,
                        generatedAt = System.currentTimeMillis()
                    )
                )
                _uiState.value = _uiState.value.copy(insightState = InsightState.Idle)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(insightState = InsightState.Error(e.message ?: "Unknown error"))
            }
        }
    }

    fun savePhoto(uri: String) {
        viewModelScope.launch {
            val photoEntity = PhotoEntity(
                id = UUID.randomUUID().toString(),
                plantId = plantId,
                photoUri = uri,
                claudeDiagnosis = null,
                timestamp = System.currentTimeMillis()
            )
            photoDao.insertPhoto(photoEntity)
            generateInsight()
        }
    }

    fun saveCareLog(action: String, notes: String) {
        viewModelScope.launch {
            val careLog = CareLogEntity(
                id = UUID.randomUUID().toString(),
                plantId = plantId,
                action = action,
                notes = notes.ifBlank { null },
                timestamp = System.currentTimeMillis()
            )
            careLogDao.insertCareLog(careLog)
        }
    }

    private fun formatCareLogLine(log: CareLogEntity): String {
        val dateFormat = java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault())
        val date = dateFormat.format(java.util.Date(log.timestamp))
        val actionLabel = when (log.action) {
            "watered" -> "Watered"
            "checked_light" -> "Light check"
            "checked_health" -> "Health check"
            "note" -> "Note"
            else -> log.action
        }
        val notes = if (log.notes != null) " · ${log.notes}" else ""
        return "• $date · $actionLabel$notes"
    }

    companion object {
        fun factory(
            plantId: String,
            plantDao: PlantDao,
            photoDao: PhotoDao,
            careLogDao: CareLogDao,
            claudeInsightDao: ClaudeInsightDao,
            claudeVisionService: ClaudeVisionService,
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PlantDetailViewModel(
                    plantId, plantDao, photoDao, careLogDao,
                    claudeInsightDao, claudeVisionService
                ) as T
        }
    }
}
