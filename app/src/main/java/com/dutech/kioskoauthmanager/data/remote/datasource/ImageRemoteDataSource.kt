package com.dutech.kioskoauthmanager.data.remote.datasource

import com.dutech.kioskoauthmanager.data.model.UploadResponseDto
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/**
 * Cliente REST (Retrofit) dedicado exclusivamente a los endpoints de subida de imágenes de FastAPI.
 * * Utiliza @Multipart para manejar la subida de archivos binarios.
 * * NOTA: Los nuevos endpoints usan el ID en la URL y el servidor se encarga del nombre del archivo y la limpieza.
 */
interface ImageRemoteDataSource {

    /**
     * Sube una foto de perfil al nuevo endpoint POST /upload/dueno/{id}.
     * El servidor genera el nombre de archivo y elimina versiones antiguas.
     *
     * @param duenoId El ID del dueño, usado para la URL.
     * @param file Parte multipart para el archivo binario (la imagen en formato WebP).
     * @return UploadResponseDto con el nombre del nuevo archivo y los eliminados.
     */
    @Multipart
    @POST("api/upload/dueno/{id}") // en mi main.py hay un comando que agrega el prefijo api/
    suspend fun uploadFotoPerfil(
        @Path(value = "id") duenoId: Int, // El ID se inyecta en la URL
        @Part file: MultipartBody.Part // La imagen como parte 'file'
    ): UploadResponseDto

    /**
     * Sube una foto de producto al nuevo endpoint POST /upload/producto/{id}.
     * El servidor genera el nombre de archivo y elimina versiones antiguas.
     *
     * @param idProducto El ID del producto, usado para la URL.
     * @param file Parte multipart para el archivo binario (la imagen en formato WebP).
     * @return UploadResponseDto con el nombre del nuevo archivo y los eliminados.
     */
    @Multipart
    @POST("api/upload/producto/{id}") // en mi main.py hay un comando que agrega el prefijo api/
    suspend fun uploadProductoItem(
        @Path(value = "id") idProducto: Int,
        @Part file: MultipartBody.Part
    ): UploadResponseDto
}