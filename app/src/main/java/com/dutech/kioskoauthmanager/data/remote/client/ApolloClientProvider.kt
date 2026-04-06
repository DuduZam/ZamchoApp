package com.dutech.kioskoauthmanager.data.remote.client

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.network.okHttpClient
import com.dutech.kioskoauthmanager.data.remote.config.NetworkConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

/**
 * Proveedor singleton de Apollo Client.
 *
 * Esta clase es responsable de crear y configurar una única instancia
 * de ApolloClient que se usará en toda la aplicación.
 *
 * El patrón Singleton asegura que solo existe una instancia del cliente,
 * lo cual es eficiente para manejar conexiones HTTP y cache.
 *
 * IMPORTANTE: Como no estamos usando Koin, este es un singleton manual.
 */
object ApolloClientProvider {

    /**
     * URL base de tu API GraphQL en FastAPI.
     *
     * IMPORTANTE: Cambia esta URL por la de tu servidor real:
     * - Desarrollo local: "http://localhost:8000/graphql" (Dispositivo físico en misma red)
     * - Producción: "https://tu-dominio.com/graphql"
     *
     * Nota: 10.0.2.2 es la IP especial del emulador de Android para acceder
     * al localhost de tu máquina de desarrollo.
     */
    private val SERVER_URL = NetworkConfig.GRAPHQL_URL // servidor conexion ip wifi

    // private const val SERVER_URL = "http://192.168.0.226:8000/graphql" // servidor conexion ip wifi ZamCho
    // private const val SERVER_URL = "http://192.168.100.65:8000/graphql" // servidor conexion ip wifi ZamCast

    /**
     * Cliente Apollo singleton (se crea solo una vez).
     *
     * La propiedad 'lazy' asegura que el cliente se inicializa solo cuando
     * se accede por primera vez, no cuando se carga la clase.
     */
    private val apolloClient: ApolloClient by lazy {
        // Creamos el cliente Apollo con la configuración
        crearApolloClient()
    }

    /**
     * Función pública para obtener la instancia del cliente Apollo.
     *
     * Esta es la única forma de acceder al cliente desde fuera de esta clase.
     *
     * @return ApolloClient - La instancia singleton configurada
     */
    fun obtenerCliente(): ApolloClient {
        return apolloClient
    }

    /**
     * Crea y configura el cliente Apollo con todas las opciones necesarias.
     *
     * Configuraciones incluidas:
     * - URL del servidor GraphQL
     * - Timeouts para conexiones
     * - Logging para debugging
     * - Cliente HTTP personalizado (OkHttp)
     *
     * @return ApolloClient configurado
     */
    private fun crearApolloClient(): ApolloClient {
        // Creamos un cliente OkHttp personalizado con logging
        val okHttpClient = crearOkHttpClient()

        // Construimos y retornamos el ApolloClient
        return ApolloClient.Builder()
            // URL del servidor GraphQL (FastAPI + Strawberry)
            .serverUrl(SERVER_URL)

            // Asignamos el cliente OkHttp personalizado
            .okHttpClient(okHttpClient)

            // Construimos el cliente
            .build()
    }

    /**
     * Crea un cliente OkHttp personalizado con interceptores y timeouts.
     *
     * OkHttp es la librería HTTP subyacente que Apollo usa para hacer peticiones.
     * Aquí configuramos timeouts y logging para mejorar el debugging.
     *
     * @return OkHttpClient configurado
     */
    private fun crearOkHttpClient(): OkHttpClient {
        // Creamos un interceptor de logging para ver las peticiones en Logcat
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            // Configuramos el nivel de logging:
            // - NONE: No muestra nada
            // - BASIC: Muestra línea de request/response
            // - HEADERS: Muestra request/response con headers
            // - BODY: Muestra request/response con headers y body completo
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Construimos el cliente OkHttp
        return OkHttpClient.Builder()
            // Agregamos el interceptor de logging
            .addInterceptor(loggingInterceptor)

            // Timeout de conexión: tiempo máximo para establecer conexión
            .connectTimeout(30, TimeUnit.SECONDS)

            // Timeout de lectura: tiempo máximo esperando respuesta del servidor
            .readTimeout(30, TimeUnit.SECONDS)

            // Timeout de escritura: tiempo máximo enviando datos al servidor
            .writeTimeout(30, TimeUnit.SECONDS)

            // Construimos el cliente
            .build()
    }

    /**
     * Función auxiliar para cambiar la URL del servidor en runtime.
     *
     * Útil si necesitas cambiar entre entornos (dev, staging, prod)
     * sin recompilar la app.
     *
     * Nota: Esto recreará el cliente Apollo, así que úsalo con cuidado.
     *
     * @param nuevaUrl La nueva URL del servidor GraphQL
     * @return ApolloClient con la nueva URL
     */
    fun crearClienteConUrl(nuevaUrl: String): ApolloClient {
        val okHttpClient = crearOkHttpClient()

        return ApolloClient.Builder()
            .serverUrl(nuevaUrl)
            .okHttpClient(okHttpClient)
            .build()
    }
}