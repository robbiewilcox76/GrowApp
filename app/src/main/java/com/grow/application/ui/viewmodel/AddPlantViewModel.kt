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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class AddPlantViewModel(
    private val plantDao: PlantDao,
    private val photoDao: PhotoDao,
    private val careLogDao: CareLogDao,
    private val claudeInsightDao: ClaudeInsightDao,
    private val claudeVisionService: ClaudeVisionService,
) : ViewModel() {

    sealed interface SaveState {
        object Idle : SaveState
        object Saving : SaveState
        object Success : SaveState
        data class Error(val message: String) : SaveState
    }

    data class AddPlantUiState(
        val nickname: String = "",
        val name: String = "",
        val variety: String = "",
        val sowDateMillis: Long = System.currentTimeMillis(),
        val location: String = "grow_light",
        val notes: String = "",
        val photoUri: String? = null,
        val saveState: SaveState = SaveState.Idle,
    ) {
        val canSave: Boolean get() = name.isNotBlank()
    }

    private val _uiState = MutableStateFlow(AddPlantUiState())
    val uiState: StateFlow<AddPlantUiState> = _uiState.asStateFlow()

    fun update(transform: AddPlantUiState.() -> AddPlantUiState) {
        _uiState.update { it.transform() }
    }

    fun save() {
        viewModelScope.launch {
            _uiState.update { it.copy(saveState = SaveState.Saving) }
            try {
                val state = _uiState.value
                val plantId = UUID.randomUUID().toString()
                val now = System.currentTimeMillis()
                plantDao.insertPlant(
                    PlantEntity(
                        id = plantId,
                        name = state.name.trim(),
                        scientificName = state.variety.trim(),
                        userNickname = state.nickname.trim().ifEmpty { null },
                        datePlanted = state.sowDateMillis,
                        location = state.location,
                        createdAt = now,
                        updatedAt = now,
                    )
                )
                state.photoUri?.let { uri ->
                    photoDao.insertPhoto(
                        PhotoEntity(
                            id = UUID.randomUUID().toString(),
                            plantId = plantId,
                            photoUri = uri,
                            timestamp = now,
                        )
                    )
                }
                if (state.notes.isNotBlank()) {
                    careLogDao.insertCareLog(
                        CareLogEntity(
                            id = UUID.randomUUID().toString(),
                            plantId = plantId,
                            action = "note",
                            notes = state.notes.trim(),
                            timestamp = now,
                        )
                    )
                }
                _uiState.update { it.copy(saveState = SaveState.Success) }

                viewModelScope.launch {
                    try {
                        val photoFile = state.photoUri?.let { File(it) }
                        val insight = claudeVisionService.analyzePlant(
                            plantName = state.nickname.trim().ifEmpty { state.name.trim() },
                            scientificName = state.variety.trim(),
                            location = state.location,
                            sowDateMillis = state.sowDateMillis,
                            careHistory = emptyList(),
                            photoFile = photoFile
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
                    } catch (_: Exception) {
                        // silently fail — user can refresh manually
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(saveState = SaveState.Error(e.message ?: "Unknown error")) }
            }
        }
    }

    companion object {
        fun factory(
            plantDao: PlantDao,
            photoDao: PhotoDao,
            careLogDao: CareLogDao,
            claudeInsightDao: ClaudeInsightDao,
            claudeVisionService: ClaudeVisionService,
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AddPlantViewModel(plantDao, photoDao, careLogDao, claudeInsightDao, claudeVisionService) as T
        }
    }
}
