package com.example.lvlupgamer

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.lvlupgamer.data.UserRepository
import com.example.lvlupgamer.screens.auth.LoginScreen
import com.example.lvlupgamer.screens.auth.RegistrationScreen
import com.example.lvlupgamer.screens.main.HomeScreen
import com.example.lvlupgamer.util.PreferencesManager
import com.example.lvlupgamer.viewModel.LoginViewModel
import com.example.lvlupgamer.viewModel.RegistrationViewModel
import com.example.lvlupgamer.viewModel.ViewModelFactory
import com.example.lvlupgamer.screens.qr.QrScannerScreen
import com.example.lvlupgamer.screens.main.qr.PermissionScreen


@Composable
fun AppNavigator(
    navController: NavHostController,
    preferencesManager: PreferencesManager,
    userRepository: UserRepository,
    startDestination: String
) {
    // Crear instancia del Factory una sola vez
    val factory = ViewModelFactory(userRepository, preferencesManager)

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            // Pasamos el factory al viewModel composable
            val loginViewModel: LoginViewModel = viewModel(factory = factory)
            LoginScreen(
                navController = navController,
                viewModel = loginViewModel
            )
        }
        composable("registration") {
            val registrationViewModel: RegistrationViewModel = viewModel(factory = factory)
            RegistrationScreen(
                navController = navController,
                viewModel = registrationViewModel
            )
        }
        composable("home") {
            // Pasamos el factory a  HomeScreentambién, para que pueda crear sus ViewModels
            HomeScreen(
                factory = factory,
                preferencesManager = preferencesManager,
                mainNavController = navController
            )
        }
        composable("request_camera_permission") {
            PermissionScreen(
                onPermissionGranted = {
                    navController.navigate("qr_scanner") {
                        popUpTo("request_camera_permission") { inclusive = true }
                    }
                }
            )
        }

        // Ruta 2: La pantalla que realmente contiene la cámara y el escáner
        composable("qr_scanner") {
            QrScannerScreen(
                onNavigateBack = { navController.popBackStack() } // Para poder volver atrás
            )
        }

    }
}
