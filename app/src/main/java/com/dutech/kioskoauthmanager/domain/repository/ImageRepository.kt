package com.dutech.kioskoauthmanager.domain.repository

import java.io.File

/**
 * Contrato de repositorio para la gestión de subida de imágenes.
 * La implementación debe devolver un Result<String> que contendrá
 * la URL relativa de la imagen guardada en caso de éxito.
 */
interface ImageRepository {

    /**
     * Sube una imagen de perfil.
     *
     * @param idDueno El ID del Dueño para generar el nombre único.
     * @param imageFile El archivo de imagen.
     * @return Result<String> que contiene la URL relativa en caso de éxito o una excepción en caso de error.
     */
    suspend fun uploadProfileImage(idDueno: Int, imageFile: File): Result<String>

    /**
     * Sube una imagen de producto.
     *
     * @param idProducto El ID del Producto.
     * @param imageFile El archivo de imagen.
     * @return Result<String> que contiene la URL relativa en caso de éxito.
     */
    suspend fun uploadProductImage(idProducto: Int, imageFile: File): Result<String>
}