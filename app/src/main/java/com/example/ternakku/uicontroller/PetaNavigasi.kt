package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.uicontroller.route.*
import com.example.ternakku.uicontroller.viewmodel.*
import com.example.ternakku.uicontroller.view.*   // HalamanHome ada di package ini
import com.example.ternakku.view.*

@Composable
fun PetaNavigasi(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = modifier
    ) {

        composable(DestinasiLogin.route) {
            val viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanLogin(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }


        composable(DestinasiRegister.route) {
            val viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanRegister(
                viewModel = viewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }


        composable(DestinasiHome.route) {
            val viewModel: HewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanHome(
                viewModel = viewModel,
                onTambahClick = { navController.navigate(DestinasiEntry.route) },
                onDetailClick = { id ->
                    navController.navigate("${DestinasiDetail.route}/$id")
                },
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiHome.route) { inclusive = true }
                    }
                }
            )
        }


        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemId) { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(DestinasiDetail.itemId).orEmpty()
            val viewModel: HewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanDetail(
                id = id,
                viewModel = viewModel,
                onEditClick = {
                    navController.navigate("${DestinasiEdit.route}/$it")
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }


        composable(DestinasiEntry.route) {
            val viewModel: HewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanEntry(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }


        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemId) { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(DestinasiEdit.itemId).orEmpty()
            val viewModel: HewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
            HalamanEdit(
                id = id,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}