package com.rork.inkscribeocr.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rork.inkscribeocr.ui.screens.HomeScreen
import com.rork.inkscribeocr.ui.screens.ScanScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home",
    ) {
        composable("home") { HomeScreen(navController = navController) }
        composable("scan") { ScanScreen(navController = navController) }
    }
}
