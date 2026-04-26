package com.grow.application.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavArgument
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.grow.application.data.local.dao.CareLogDao
import com.grow.application.data.local.dao.ClaudeInsightDao
import com.grow.application.data.local.dao.PhotoDao
import com.grow.application.data.local.dao.PlantDao
import com.grow.application.data.remote.claude.ClaudeVisionService
import com.grow.application.di.AppDependencies
import com.grow.application.ui.layout.MainLayout
import com.grow.application.ui.screens.AddPlantScreen
import com.grow.application.ui.screens.CameraScreen
import com.grow.application.ui.screens.PlantDetailScreen
import com.grow.application.ui.screens.PlantListScreen
import com.grow.application.ui.screens.TestScreen
import com.grow.application.ui.viewmodel.AddPlantViewModel
import com.grow.application.ui.viewmodel.MainViewModel
import com.grow.application.ui.viewmodel.PlantDetailViewModel
import com.grow.application.ui.viewmodel.PlantListViewModel

object Routes {
    const val PLANT_LIST = "plant_list"
    const val ADD_PLANT = "add_plant"
    const val ADD_PLANT_CAMERA = "add_plant_camera"
    const val PLANT_DETAIL = "plant_detail/{plantId}"
    const val CAMERA = "camera"
    const val PROFILE = "profile"
    const val TEST = "test"

    fun plantDetail(plantId: String) = "plant_detail/$plantId"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavGraph(
    navController: NavHostController,
    plantDao: PlantDao,
    photoDao: PhotoDao,
    careLogDao: CareLogDao,
    claudeInsightDao: ClaudeInsightDao,
    claudeVisionService: ClaudeVisionService,
) {
    NavHost(
        navController = navController,
        startDestination = Routes.PLANT_LIST
    ) {
        composable(Routes.PLANT_LIST) {
            val mainViewModel: MainViewModel = viewModel()
            val plantListViewModel: PlantListViewModel = viewModel(
                factory = PlantListViewModel.factory(plantDao, photoDao)
            )
            val selectedTab = mainViewModel.selectedTab.collectAsState()
            val plants = plantListViewModel.plants.collectAsState()

            MainLayout(
                title = "My Plants",
                viewModel = mainViewModel,
                navController = navController,
                selectedTab = selectedTab.value,
                onFabClick = { navController.navigate(Routes.ADD_PLANT) }
            ) { paddingValues ->
                PlantListScreen(plants.value, Modifier.padding(paddingValues)) { plantId ->
                    navController.navigate(Routes.plantDetail(plantId))
                }
            }
        }

        composable(Routes.ADD_PLANT) { navBackStackEntry ->
            val viewModel: AddPlantViewModel = viewModel(
                factory = AddPlantViewModel.factory(plantDao, photoDao, careLogDao, claudeInsightDao, claudeVisionService)
            )

            // Receive photo URI returned from the camera screen
            val photoUri = navBackStackEntry.savedStateHandle
                .getStateFlow<String?>("photo_uri", null)
                .collectAsState()

            LaunchedEffect(photoUri.value) {
                photoUri.value?.let { uri ->
                    viewModel.update { copy(photoUri = uri) }
                    navBackStackEntry.savedStateHandle.remove<String>("photo_uri")
                }
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Add Plant", fontWeight = FontWeight.SemiBold) },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    )
                }
            ) { paddingValues ->
                AddPlantScreen(
                    viewModel = viewModel,
                    modifier = Modifier.padding(paddingValues),
                    onSaved = { navController.popBackStack() },
                    onNavigateToCamera = { navController.navigate(Routes.ADD_PLANT_CAMERA) }
                )
            }
        }

        composable(Routes.ADD_PLANT_CAMERA) {
            CameraScreen { file ->
                navController.previousBackStackEntry?.savedStateHandle?.set("photo_uri", file.absolutePath)
                navController.popBackStack()
            }
        }

        composable(Routes.CAMERA) {
            CameraScreen() {}
        }

        composable(Routes.PROFILE) {
            val viewModel: MainViewModel = viewModel()
            val selectedTab = viewModel.selectedTab.collectAsState()
            MainLayout(
                title = "Profile",
                viewModel = viewModel,
                navController = navController,
                selectedTab = selectedTab.value
            ) {
                // TODO: ProfileScreen
            }
        }

        composable(
            route = Routes.PLANT_DETAIL,
            arguments = listOf(navArgument("plantId") { type = NavType.StringType })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getString("plantId")!!
            val detailViewModel: PlantDetailViewModel = viewModel(
                factory = PlantDetailViewModel.factory(
                    plantId, plantDao, photoDao, careLogDao, claudeInsightDao, claudeVisionService
                )
            )

            val photoUri = backStackEntry.savedStateHandle
                .getStateFlow<String?>("photo_uri", null)
                .collectAsState()

            LaunchedEffect(photoUri.value) {
                photoUri.value?.let { uri ->
                    detailViewModel.savePhoto(uri)
                    backStackEntry.savedStateHandle.remove<String>("photo_uri")
                }
            }

            val plant = detailViewModel.uiState.collectAsState().value.plant

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(plant?.userNickname ?: plant?.name ?: "", fontWeight = FontWeight.SemiBold) },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    )
                }
            ) { paddingValues ->
                PlantDetailScreen(
                    viewModel = detailViewModel,
                    modifier = Modifier.padding(paddingValues),
                    onNavigateToCamera = { navController.navigate(Routes.ADD_PLANT_CAMERA) }
                )
            }
        }

        composable(Routes.TEST) {
            TestScreen(plantDao, claudeVisionService)
        }
    }
}
