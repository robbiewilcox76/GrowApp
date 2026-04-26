package com.grow.application.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.grow.application.data.local.dao.PhotoDao
import com.grow.application.data.local.dao.PlantDao
import com.grow.application.ui.components.PlantProfileTileData
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class PlantListViewModel(
    private val plantDao: PlantDao,
    private val photoDao: PhotoDao,
) : ViewModel() {

    val plants: StateFlow<List<PlantProfileTileData>> = plantDao
        .getAllPlants()
        .map { entities ->
            entities.map { plant ->
                val latestPhoto = photoDao.getLatestPhotoForPlant(plant.id)
                PlantProfileTileData(
                    id = plant.id,
                    name = plant.userNickname ?: plant.name,
                    species = plant.scientificName.ifEmpty { null },
                    imageUrl = latestPhoto?.photoUri ?: "",
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    companion object {
        fun factory(plantDao: PlantDao, photoDao: PhotoDao) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PlantListViewModel(plantDao, photoDao) as T
        }
    }
}
