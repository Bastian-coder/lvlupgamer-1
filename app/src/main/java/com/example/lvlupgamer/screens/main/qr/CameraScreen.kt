package com.example.lvlupgamer.screens.main.qr

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale

// Este podría ser tu "MainScreen" o la pantalla previa al escáner QR
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MainScreen(
    onNavigateToQrScanner: () -> Unit // Lambda para navegar a la siguiente pantalla
) {
    // 1. Recordamos el estado del permiso de la cámara
    val cameraPermissionState = rememberPermissionState(
        permission = Manifest.permission.CAMERA
    )
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 2. Verificamos el estado del permiso
        if (cameraPermissionState.status.isGranted) {
            // El permiso está concedido, puedes navegar directamente
            Text("Permiso de cámara concedido.")
            Button(onClick = onNavigateToQrScanner) {
                Text("Abrir escáner QR")
            }
            // Opcionalmente, puedes invocar onNavigateToQrScanner() directamente
            // si quieres navegar automáticamente al tener el permiso.

        } else {
            // El permiso no está concedido, mostramos la lógica para solicitarlo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val textToShow = if (cameraPermissionState.status.shouldShowRationale) {
                    // Si el usuario ya lo ha denegado antes, muestra una explicación
                    "El acceso a la cámara es importante para escanear códigos QR. Por favor, concede el permiso."
                } else {
                    // Si es la primera vez, simplemente pide el permiso
                    "Para usar el escáner de QR, necesitamos tu permiso para acceder a la cámara."
                }

                Text(textToShow)
                Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                    Text("Solicitar permiso")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    MainScreen(onNavigateToQrScanner = {})
}
