package com.dutech.kioskoauthmanager.data.model

import kotlinx.serialization.Serializable

/**
 * DTO para la respuesta del endpoint de subida de imágenes de FastAPI (REST).
 * Contiene información sobre el archivo guardado y los archivos antiguos eliminados.
 */
@Serializable
data class UploadResponseDto(
    val mensaje: String, // Mensaje de éxito/error de FastAPI
    val filename: String, // Nombre del archivo que se guardó (ej: dueno23_20251201.webp)
    val archivos_eliminados: List<String>, // Lista de nombres de archivos que se borraron
    val url: String // URL relativa de la imagen (/imagenes/perfil/...)
)