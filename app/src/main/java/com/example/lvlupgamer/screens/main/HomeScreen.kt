package com.example.lvlupgamer.screens.main

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.lvlupgamer.util.PreferencesManager
import com.example.lvlupgamer.viewModel.*
// Importación necesaria para la pantalla de Posts
import com.example.lvlupgamer.ui.screen.PostScreen

// Definición de las secciones del menú inferior
sealed class HomeSections(val route: String, val label: String, val icon: ImageVector) {
    object Catalog : HomeSections("catalog", "Catálogo", Icons.Filled.Home)
    object Cart : HomeSections("cart", "Carrito", Icons.Filled.ShoppingCart)
    object Posts : HomeSections("posts", "Posts", Icons.Filled.List) // Nueva sección
    object Profile : HomeSections("profile", "Perfil", Icons.Filled.AccountCircle)
    object ProductManagement : HomeSections("product_management", "Productos", Icons.Filled.Edit)
    object Support : HomeSections("support", "Soporte", Icons.Filled.Info)
}

val homeSections = listOf(
    HomeSections.Catalog,
    HomeSections.Cart,
    HomeSections.Posts, // Añadida al menú
    HomeSections.Profile,
    HomeSections.ProductManagement,
    HomeSections.Support
)

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun HomeScreen(
    factory: ViewModelFactory,
    preferencesManager: PreferencesManager,
    mainNavController: NavHostController
) {
    val homeNavController = rememberNavController()

    val catalogViewModel: CatalogViewModel = viewModel(factory = factory)
    val cartViewModel: CartViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)
    val productManagementViewModel: ProductManagementViewModel = viewModel(factory = factory)
    val postViewModel: PostViewModel = viewModel()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mainNavController.navigate("request_camera_permission") }
            ) {
                Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = "Escanear QR")
            }
        },
        bottomBar = {
            // Aquí llamamos a la función que estaba faltando
            BottomNavigationBar(navController = homeNavController)
        }
    ) { innerPadding ->
        NavHost(
            navController = homeNavController,
            startDestination = HomeSections.Catalog.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(HomeSections.Catalog.route) {
                CatalogScreen(viewModel = catalogViewModel)
            }
            composable(HomeSections.Cart.route) {
                CartScreen(viewModel = cartViewModel)
            }
            // Integración de la pantalla de Posts
            composable(HomeSections.Posts.route) {
                PostScreen(viewModel = postViewModel)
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