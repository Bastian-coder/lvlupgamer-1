package com.example.lvlupgamer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.example.lvlupgamer.data.AppDatabase
import com.example.lvlupgamer.data.UserRepository
import com.example.lvlupgamer.data.entities.ProductEntity
import com.example.lvlupgamer.ui.theme.Prueba_2_levelupTheme
import com.example.lvlupgamer.util.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val preferencesManager = PreferencesManager(this)
        val database = AppDatabase.getDatabase(this)
        val userRepository = UserRepository(
            userDao = database.userDao(),
            productDao = database.productDao(),
            cartDao = database.cartDao()
        )

        val initialProductSetupScope = CoroutineScope(Dispatchers.IO)
        initialProductSetupScope.launch {
            if (userRepository.getProductCount() == 0) {
                val products = listOf(
                    ProductEntity("JM001", "Catan", 29990.0, "Juego de estrategia", "Juegos de Mesa"),
                    ProductEntity("AC001", "Control Xbox", 59990.0, "Control inalámbrico", "Accesorios"),
                    ProductEntity("CO001", "PS5", 549990.0, "Consola Sony", "Consolas")
                )
                userRepository.insertAllProducts(products)
            }
        }

        WindowCompat.setDecorFitsSystemWindows(window, false)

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
    }
}