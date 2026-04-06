package com.dutech.kioskoauthmanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest

/**
 * Muestra la imagen a pantalla completa (o en un overlay) dentro de un Dialog.
 *
 * @param imageUrl La URL o URI de la imagen para cargar con Coil.
 * @param onDismissRequest Callback que se llama cuando se hace clic fuera del diálogo.
 * @param contentDescription Descripción de accesibilidad para la imagen.
 */
@Composable
fun ExpandedImageDialog(
    imageUrl: String, // La URL o URI de la imagen
    onDismissRequest: () -> Unit, // Callback al hacer clic fuera
    contentDescription: String, // Descripción de accesibilidad
    // La petición de imagen se pasa para asegurar que se usa el mismo contexto y configuraciones
    imageRequest: ImageRequest
) {
    // Usamos Dialog para tener un overlay a pantalla completa
    Dialog(
        onDismissRequest = onDismissRequest, // Cierra al hacer clic fuera
        properties = DialogProperties(usePlatformDefaultWidth = false) // Ocupa tod0 el ancho/alto
    ) {
        // La caja contenedora que actúa como fondo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f)) // Fondo oscuro semitransparente
                .clickable { onDismissRequest() } // Clic en el fondo cierra el diálogo
        ) {
            // La imagen expandida. Usa un ContentScale diferente (como Fit) para que quepa bien.
            AsyncImage(
                model = imageRequest.newBuilder().data(imageUrl).build(), // Reutilizamos el ImageRequest original
                contentDescription = contentDescription,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .clickable(enabled = false) {}, // Bloquea clics dentro de la imagen
                contentScale = ContentScale.Fit // Asegura que la imagen completa sea visible
            )
        }
    }
}