package com.grow.application

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.grow.application.di.AppDependencies
import com.grow.application.ui.navigation.AppNavGraph
import com.grow.application.ui.theme.GrowAppTheme

class MainActivity : ComponentActivity() {
    private val plantDao by lazy { AppDependencies.plantDao(this) }
    private val photoDao by lazy { AppDependencies.photoDao(this) }
    private val careLogDao by lazy { AppDependencies.careLogDao(this) }
    private val claudeInsightDao by lazy { AppDependencies.claudeInsightDao(this) }
    private val claudeVisionService by lazy { AppDependencies.claudeVisionService() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GrowAppTheme {
                val navController = rememberNavController()
                AppNavGraph(navController, plantDao, photoDao, careLogDao, claudeInsightDao, claudeVisionService)
            }
        }
    }
}