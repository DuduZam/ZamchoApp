package com.dutech.kioskoauthmanager.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import coil.request.ImageRequest

// ... otras importaciones

/**
 * Componente que muestra una imagen y la expande en un diálogo al hacer clic.
 *
 * @param imageUrl La URL o URI de la imagen.
 * @param imageRequest La solicitud de imagen de Coil, incluyendo el contexto.
 * @param modifier Modificador para el AsyncImage normal.
 * @param contentDescription Descripción de accesibilidad.
 * @param normalContent El Composable que se muestra cuando la imagen no está expandida (tu AsyncImage original).
 */
@Composable
fun ClickableImageWithExpansion(
    imageUrl: String, // La URL o URI de la imagen
    imageRequest: ImageRequest, // La solicitud de imagen de Coil
    modifier: Modifier = Modifier, // Modificador para el AsyncImage normal
    contentDescription: String? = null, // Descripción de accesibilidad
    normalContent: @Composable (onClick: () -> Unit) -> Unit // El Composable que se muestra cuando la imagen no está expandida
) {
    // Estado para controlar si el diálogo de imagen expandida está visible
    var isExpanded by remember { mutableStateOf(false) }

    // El contenido normal (tu AsyncImage)
    normalContent{ isExpanded = true }

    // El diálogo de expansión
    if (isExpanded) {
        ExpandedImageDialog(
            imageUrl = imageUrl,
            onDismissRequest = { isExpanded = false }, // Al hacer clic fuera, se cierra
            contentDescription = contentDescription ?: "Imagen expandida",
            imageRequest = imageRequest
        )
    }
}