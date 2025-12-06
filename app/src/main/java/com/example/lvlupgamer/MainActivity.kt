package com.example.lvlupgamer

import com.example.lvlupgamer.data.UserRepository
import com.example.lvlupgamer.data.entities.ProductEntity
import com.example.lvlupgamer.viewModel.PostViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.lvlupgamer.data.AppDatabase
import com.example.lvlupgamer.ui.theme.Prueba_2_levelupTheme
import com.example.lvlupgamer.util.PreferencesManager
import com.example.lvlupgamer.ui.screen.PostScreen


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Inicializar DataStore (para gestión de sesión)
        val preferencesManager = PreferencesManager(this)

        // 2. Inicializar Room (Base de datos) y Repositorio
        val database = AppDatabase.getDatabase(this)
        val userRepository = UserRepository(
            userDao = database.userDao(),
            productDao = database.productDao(),
            cartDao = database.cartDao()
        )

        // 3. Pre-poblar la base de datos de productos (si está vacía)
        val initialProductSetupScope = CoroutineScope(Dispatchers.IO)
        initialProductSetupScope.launch {
            if (userRepository.getProductCount() == 0) {
                val products = listOf(
                    ProductEntity(
                        id = "JM001",
                        categoria = "Juegos de Mesa",
                        nombre = "Catan",
                        precio = 29990.0,
                        descripcion = "Un clásico juego de estrategia..."
                    ),
                    ProductEntity(
                        id = "JM002",
                        categoria = "Juegos de Mesa",
                        nombre = "Carcassonne",
                        precio = 24990.0,
                        descripcion = "Un juego de colocación de fichas..."
                    ),
                    ProductEntity(
                        id = "AC001",
                        categoria = "Accesorios",
                        nombre = "Controlador Inalámbrico Xbox Series X",
                        precio = 59990.0,
                        descripcion = "Ofrece una experiencia cómoda..."
                    ),
                    ProductEntity(
                        id = "AC002",
                        categoria = "Accesorios",
                        nombre = "Auriculares Gamer HyperX Cloud II",
                        precio = 79990.0,
                        descripcion = "Sonido envolvente con micrófono desmontable..."
                    ),
                    ProductEntity(
                        id = "CO001",
                        categoria = "Consolas",
                        nombre = "PlayStation 5",
                        precio = 549990.0,
                        descripcion = "La consola de última generación de Sony..."
                    ),
                    ProductEntity(
                        id = "CG001",
                        categoria = "Computadores Gamers",
                        nombre = "PC Gamer ASUS ROG Strix",
                        precio = 1299990.0,
                        descripcion = "Un potente equipo para gamers exigentes..."
                    ),
                    ProductEntity(
                        id = "SG001",
                        categoria = "Sillas Gamers",
                        nombre = "Silla Gamer Secretlab Titan",
                        precio = 349990.0,
                        descripcion = "Diseñada para el máximo confort..."
                    ),
                    ProductEntity(
                        id = "MS001",
                        categoria = "Mouse",
                        nombre = "Mouse Gamer Logitech G502 HERO",
                        precio = 49990.0,
                        descripcion = "Sensor de alta precisión y botones personalizables..."
                    ),
                    ProductEntity(
                        id = "MP001",
                        categoria = "Mousepad",
                        nombre = "Mousepad Razer Goliathus Extended Chroma",
                        precio = 29990.0,
                        descripcion = "Área amplia con iluminación RGB..."
                    ),
                    ProductEntity(
                        id = "PP001",
                        categoria = "Poleras Personalizadas",
                        nombre = "Polera Gamer 'Level-Up'",
                        precio = 14990.0,
                        descripcion = "Camiseta cómoda y personalizable..."
                    )
                )

                userRepository.insertAllProducts(products)
            }
        }
        // 4. Jetpack Compose con tema principal
        setContent {
            Prueba_2_levelupTheme {
                val isLoggedIn by preferencesManager.isLoggedInFlow.collectAsState(initial = false)
                val startDestination = if (isLoggedIn) "home" else "login"
                val navController = rememberNavController()

                AppNavigator(
                    navController = navController,
                    preferencesManager = preferencesManager,
                    userRepository = userRepository,
                    startDestination = startDestination
                )
            }
        }

        // 5. Permite que la app dibuje contenido debajo de las barras del sistema
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // 6. Jetpack Compose con PostScreen
        setContent {
            Prueba_2_levelupTheme {
                val postViewModel: PostViewModel = viewModel()
                PostScreen(viewModel = postViewModel)
            }
        }
    }
}






