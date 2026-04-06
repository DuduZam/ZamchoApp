package com.dutech.kioskoauthmanager.data.remote.client

import com.dutech.kioskoauthmanager.data.remote.config.NetworkConfig
import com.dutech.kioskoauthmanager.data.remote.datasource.ImageRemoteDataSource
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit


/**
 * Objeto Singleton que maneja la configuración de red.
 * Centraliza la creación de OkHttp y Retrofit.
 */
object RetrofitClient {

    // 1. Configuración de JSON (Lenient para evitar errores tontos)
    private val json = Json {
        ignoreUnknownKeys = true // Ignora campos que existen en la respuesta pero no en el DTO
        isLenient = true // Permite campos extra en la respuesta
        encodeDefaults = true // Incluye campos con valores por defecto en la solicitud
    }

    // 2. Cliente HTTP Base (Timeouts, Logs, etc)
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS) // Aumentado para subida de imágenes
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // 3. Instancia de Retrofit configurada
    private val retrofit: Retrofit by lazy {
        val contentType = "application/json".toMediaType()

        Retrofit.Builder()
            .baseUrl(NetworkConfig.BASE_URL)
//            .baseUrl("http://192.168.100.65:8000/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType)) // Aquí conecta la serialización
            .build()
    }

    // 4. Exponemos los servicios (APIs) públicamente
    // Esto es lo único que tu RepositoryProvider necesita llamar
    val imageApi: ImageRemoteDataSource by lazy {
        retrofit.create(ImageRemoteDataSource::class.java)
    }
}