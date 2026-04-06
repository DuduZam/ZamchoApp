package com.dutech.kioskoauthmanager.core.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * Procesa y optimiza una imagen desde una Uri para el sistema POS.
 * * Esta función realiza tres niveles de optimización:
 * 1. Reducción de lectura: Carga la imagen a la mitad de su tamaño original para evitar errores de memoria (RAM).
 * 2. Redimensionamiento: Ajusta la imagen a un máximo de 800px (ideal para perfiles y miniaturas de productos).
 * 3. Compresión WebP: Convierte y comprime el archivo a formato WebP con calidad 50% para minimizar el peso.
 *
 * @param context El contexto de la aplicación necesario para acceder al ContentResolver y al directorio de caché.
 * @param uri La ubicación de la imagen seleccionada (galería o cámara).
 * @return Un objeto [File] que apunta al archivo .webp temporal creado, o null si ocurre un error en el proceso.
 */
fun uriToWebpFile(context: Context, uri: Uri): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)

        // 1. Configuración para leer la imagen ya reducida (ahorra RAM)
        val options = BitmapFactory.Options().apply {
            inSampleSize = 2 // Lee la imagen a la mitad de su tamaño original
        }
        val bitmap = BitmapFactory.decodeStream(inputStream, null, options) ?: return null

        // 2. Definimos un tamaño máximo (800px es ideal para productos y perfiles)
        val maxSize = 800
        val width = bitmap.width
        val height = bitmap.height

        val scaledBitmap = if (width > maxSize || height > maxSize) {
            val ratio = width.toFloat() / height.toFloat()
            val targetWidth = if (ratio > 1) maxSize else (maxSize * ratio).toInt()
            val targetHeight = if (ratio > 1) (maxSize / ratio).toInt() else maxSize
            Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
        } else {
            bitmap
        }

        // 3. Crear el archivo temporal
        val tempFile = File.createTempFile("pos_img_", ".webp", context.cacheDir)

        FileOutputStream(tempFile).use { outStream ->
            val format = if (android.os.Build.VERSION.SDK_INT >= 30) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                Bitmap.CompressFormat.WEBP
            }

            // 4. Compresión agresiva pero eficiente (Calidad 50)
            scaledBitmap.compress(format, 50, outStream)
        }

        // Limpiar memoria RAM
        if (scaledBitmap != bitmap) bitmap.recycle()
        scaledBitmap.recycle()

        tempFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

/**
 * Función utilitaria para procesar imágenes.
 * Recibe una Uri, la comprime a WebP y la guarda en un archivo temporal.
 *
 * @param context Contexto de la aplicación.
 * @param uri Uri de la imagen a procesar.
 * @return File? Instancia de archivo temporal o null en caso de error.
 */
//fun uriToWebpFile(context: Context, uri: Uri): File? {
//    try {
//        // 1. Usamos 'use' para asegurar que el flujo de entrada se cierre al terminar
//        val inputStream = context.contentResolver.openInputStream(uri)
//
//        // 2. Decodificamos el flujo a un Bitmap (la imagen en memoria)
//        val bitmap = BitmapFactory.decodeStream(inputStream) ?: return null
//
//        // 3. Creamos un archivo temporal en la caché de la app (se borra eventualmente)
//        // Prefijo "temp_", extensión ".webp"
//        val tempFile = File.createTempFile("temp_image", ".webp", context.cacheDir)
//
//        // 4. Preparamos el flujo para escribir en ese archivo temporal
//        FileOutputStream(tempFile).use { outStream ->
//
//            // 5. Determinamos el formato WebP según la versión de Android
//            val format = if (android.os.Build.VERSION.SDK_INT >= 30) {
//                Bitmap.CompressFormat.WEBP_LOSSY // Android 11+
//            } else {
//                Bitmap.CompressFormat.WEBP // Android anteriores
//            }
//
//            // 6. Comprimimos el bitmap al archivo temporal (Calidad 80)
//            bitmap.compress(format, 80, outStream)
//        }
//
//        // 7. Limpiamos el bitmap de la RAM inmediatamente
//        bitmap.recycle()
//
//        // 8. Devolvemos el ARCHIVO físico listo para Retrofit
//        return tempFile
//
//    } catch (e: Exception) {
//        e.printStackTrace()
//        return null // Si algo falla, devolvemos null
//    }
//}