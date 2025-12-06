package com.example.lvlupgamer.screens.main.qr

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.*

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionScreen(onPermissionGranted: () -> Unit) {
    val cameraPermissionState = rememberPermissionState(permission = Manifest.permission.CAMERA)
    val context = LocalContext.current

    // Navega automáticamente si el permiso ya está concedido
    LaunchedEffect(cameraPermissionState) {
        if (cameraPermissionState.status.isGranted) {
            onPermissionGranted()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val textToShow = when {
            // Si el usuario lo denegó permanentemente, muéstrale cómo activarlo en ajustes
            cameraPermissionState.status.shouldShowRationale.not() && cameraPermissionState.status.isGranted.not() -> {
                "Permiso de cámara denegado permanentemente. Para usar el escáner QR, por favor, actívalo desde los ajustes de la aplicación."
            }
            // Si el usuario lo ha denegado antes, muestra una explicación
            cameraPermissionState.status.shouldShowRationale -> {
                "El acceso a la cámara es necesario para escanear el código QR de tu compra. Por favor, concede el permiso."
            }
            // Primera vez que se pide o estado inicial
            else -> {
                "Para validar tu compra con QR, necesitamos tu permiso para usar la cámara."
            }
        }

        Text(textToShow, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            if (cameraPermissionState.status.shouldShowRationale.not() && cameraPermissionState.status.isGranted.not()){
                // Abre los ajustes de la app si el permiso está denegado permanentemente
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                intent.data = Uri.fromParts("package", context.packageName, null)
                context.startActivity(intent)
            } else {
                cameraPermissionState.launchPermissionRequest()
            }
        }) {
            val buttonText = if (cameraPermissionState.status.shouldShowRationale.not() && cameraPermissionState.status.isGranted.not()){
                "Abrir Ajustes"
            } else {
                "Conceder Permiso"
            }
            Text(buttonText)
        }
    }
}
