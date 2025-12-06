package com.example.lvlupgamer.screens.main

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home // Placeholder for Catalog
import androidx.compose.material.icons.filled.Info // Placeholder for Support
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.lvlupgamer.util.PreferencesManager // Importa PreferencesManager
import com.example.lvlupgamer.viewModel.* // Importa todos tus ViewModels y el Factory

// Define las rutas internas de la Home
sealed class HomeSections(val route: String, val label: String, val icon: ImageVector) {
    object Catalog : HomeSections("catalog", "Catálogo", Icons.Filled.Home)
    object Cart : HomeSections("cart", "Carrito", Icons.Filled.ShoppingCart)
    object Profile : HomeSections("profile", "Perfil", Icons.Filled.AccountCircle)
    object ProductManagement : HomeSections("product_management", "Productos", Icons.Filled.Edit)
    object Support : HomeSections("support", "Soporte", Icons.Filled.Info)
}

// Lista de secciones para la barra de navegación
val homeSections = listOf(
    HomeSections.Catalog,
    HomeSections.Cart,
    HomeSections.Profile,
    HomeSections.ProductManagement,
    HomeSections.Support
)

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter") // El padding se usa en el NavHost interno
@Composable
fun HomeScreen(
    factory: ViewModelFactory, // Recibe el Factory para crear ViewModels
    preferencesManager: PreferencesManager, // Podría ser necesario para alguna lógica directa
    mainNavController: NavHostController // El controlador principal para logout
) {
    // Controlador de navegación *interno* para las secciones de Home
    val homeNavController = rememberNavController()
    val catalogViewModel: CatalogViewModel = viewModel(factory = factory)
    val cartViewModel: CartViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)
    val productManagementViewModel : ProductManagementViewModel = viewModel(factory = factory)
    // Añade instancias para EventMapViewModel y SupportViewModel si los creas y necesitan el factory

    Scaffold(
        // --- INICIO DE LA CORRECCIÓN ---
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Navega a la pantalla que solicita el permiso de la cámara
                    mainNavController.navigate("request_camera_permission")
                }
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = "Escanear QR de Compra"
                )
            }
        },
        // --- FIN DE LA CORRECCIÓN ---
        bottomBar = {
            BottomNavigationBar(navController = homeNavController)
        }
    ) { innerPadding ->
        NavHost(
            navController = homeNavController,
            startDestination = HomeSections.Catalog.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // ... (todas tus rutas composable internas como catalog, cart, etc. se quedan igual)
            composable(HomeSections.Catalog.route) {
                CatalogScreen(
                    viewModel = catalogViewModel,
                )
            }
            composable(HomeSections.Cart.route) {
                CartScreen(viewModel = cartViewModel)
            }
            composable(HomeSections.Profile.route) {
                ProfileScreen(
                    viewModel = profileViewModel,
                    onLogout = {
                        mainNavController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }
            composable(HomeSections.ProductManagement.route) {
                ProductManagementScreen(viewModel = productManagementViewModel)
            }
            composable(HomeSections.Support.route) {
                SupportScreen()
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        homeSections.forEach { section ->
            NavigationBarItem(
                icon = { Icon(section.icon, contentDescription = section.label) },
                label = { Text(section.label) },
                selected = currentDestination?.hierarchy?.any { it.route == section.route } == true,
                onClick = {
                    navController.navigate(section.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}