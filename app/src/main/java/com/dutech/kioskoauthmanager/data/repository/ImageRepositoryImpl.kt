package com.dutech.kioskoauthmanager.data.repository

import android.util.Log
import com.dutech.kioskoauthmanager.data.remote.datasource.ImageRemoteDataSource
import com.dutech.kioskoauthmanager.domain.repository.ImageRepository
import okhttp3.MediaType.Companion.toMediaType
// Importaciones de OkHttp y File
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

/**
 * Implementación del repositorio de imágenes usando Retrofit.
 * Adaptada para usar los nuevos endpoints de FastAPI que gestionan el nombre de archivo y la limpieza.
 *
 * Clean Architecture: Pertenece a la capa DATA.
 */
class ImageRepositoryImpl(
    private val imageApi: ImageRemoteDataSource // Cliente Retrofit
) : ImageRepository {

    /**
     * Sube una foto de perfil del dueño al servidor.
     *
     * @param idDueno El ID del dueño (se envía como parte de la ruta).
     * @param imageFile El archivo de imagen temporal (ya comprimido a WebP).
     * @return Result<String> que contiene la URL relativa de la nueva imagen si es exitoso.
     */
    override suspend fun uploadProfileImage(idDueno: Int, imageFile: File): Result<String> =
        try {
            // 1. Definir el tipo MIME (es .webp, pero siempre es bueno ser explícito)
            val mimeType = "image/webp".toMediaType()

            // 2. Crear el RequestBody a partir del archivo temporal
            val requestBody = imageFile.asRequestBody(mimeType)

            // 3. Crear la parte Multipart 'file'. El nombre 'file' debe coincidir con FastAPI.
            // EL NOMBRE DEL ARCHIVO AQUÍ ES TEMPORAL Y NO AFECTA AL SERVIDOR.
            val filePart = MultipartBody.Part.createFormData(
                name = "file",
                filename = imageFile.name, // Usamos el nombre del archivo temporal, pero FastAPI lo ignorará.
                body = requestBody
            )

            // 4. Llamar al nuevo endpoint (solo con ID y el archivo)
            val response = imageApi.uploadFotoPerfil(
                duenoId = idDueno,
                file = filePart
            )

            // 5. Devolver la URL relativa que FastAPI nos dio
            Result.success(response.url)

        } catch (e: Exception) {
            // Manejo de errores genérico y específico de HTTP
            if (e is retrofit2.HttpException) {
                // 🔥 Aquí se ve el error real de FastAPI (ej: 400 Bad Request)
                val errorBody = e.response()?.errorBody()?.string()
                Log.e("UPLOAD_ERROR", "FASTAPI HTTP Error: $errorBody")
            } else {
                Log.e("UPLOAD_ERROR", "Error de red/conversión: ${e.message}")
            }
            Result.failure(e)
        }

    /**
     * Sube una foto de producto al servidor.
     *
     * @param idProducto El ID del producto (se envía como parte de la ruta).
     * @param imageFile El archivo de imagen temporal (ya comprimido a WebP).
     * @return Result<String> que contiene la URL relativa de la nueva imagen si es exitoso.
     */
    override suspend fun uploadProductImage(idProducto: Int, imageFile: File): Result<String> =
        try {
            val mimeType = "image/webp".toMediaType()
            val requestBody = imageFile.asRequestBody(mimeType)

            val filePart = MultipartBody.Part.createFormData(
                name = "file",
                filename = imageFile.name,
                body = requestBody
            )

            val response = imageApi.uploadProductoItem(
                idProducto = idProducto,
                file = filePart
            )
            println(response.url)
            Result.success(response.url)

        } catch (e: Exception) {
            if (e is retrofit2.HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                Log.e("UPLOAD_ERROR", "FASTAPI HTTP Error: $errorBody")
            } else {
                Log.e("UPLOAD_ERROR", "Error de red/conversión: ${e.message}")
            }
            Result.failure(e)
        }
}