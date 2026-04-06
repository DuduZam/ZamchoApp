package com.dutech.kioskoauthmanager.data.remote.config

/**
 * Objeto centralizado para la configuración de red.
 * Cambia la IP aquí y se actualizará en toda la app.
 */
object NetworkConfig {
    // 1. Define tu IP y Puerto actuales
    private const val IP_ADDRESS = "192.168.1.199"
//    private const val IP_ADDRESS = "192.168.100.65" casa Eduardo
    private const val PORT = "8000"

    // 2. Construye la URL base para Retrofit y las imagenes
    val BASE_URL = "http://$IP_ADDRESS:$PORT/"

    // Base para que pueda guardarse el enlace
    val DIR_IMG = "$IP_ADDRESS:$PORT"

    // 3. Construye la URL de GraphQL para Apollo basada en la URL principal
    val GRAPHQL_URL = "${BASE_URL}graphql"

    // TODO NO TE OLVIDES CAMBIAR LA FOTOURL EN LA BD CON SQL SERVER
}