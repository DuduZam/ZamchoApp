package com.dutech.kioskoauthmanager.domain.repository

import com.dutech.kioskoauthmanager.domain.model.DuenoSession

/**
 * Interfaz del repositorio de autenticación.
 *
 * Define el contrato para manejar la autenticación con el servidor.
 * Esta interfaz pertenece a la capa de DOMINIO y NO conoce sobre GraphQL, Apollo,
 * ni ninguna tecnología de implementación.
 *
 * SOLID - Dependency Inversion Principle:
 * Las capas superiores (UseCase, ViewModel) dependen de esta ABSTRACCIÓN,
 * no de la implementación concreta (AutenticacionRepositoryImpl).
 *
 * SOLID - Single Responsibility Principle:
 * Solo se encarga de la autenticación con el servidor.
 * NO maneja persistencia local (eso es SessionRepository).
 */
interface AutenticacionRepository {

    /**
     * Intenta autenticar al usuario con el servidor.
     *
     * Envía las credenciales al backend y retorna los datos del usuario
     * si las credenciales son válidas.
     *
     * Esta función NO guarda la sesión localmente, solo se comunica con el servidor.
     * El UseCase o ViewModel será responsable de llamar a SessionRepository.guardarSesion()
     * si el login es exitoso.
     *
     * @param correo El correo electrónico del usuario
     * @param contrasena La contraseña del usuario
     * @return Result<DuenoSession> - Success con datos del usuario o Failure con error
     */
    suspend fun login(correo: String, contrasena: String): Result<DuenoSession>

    /**
     * Nota sobre por qué NO incluimos logout aquí:
     *
     * El logout típicamente solo limpia datos locales (SessionRepository.cerrarSesion).
     * Si tu API requiere notificar al servidor sobre el logout (por ejemplo, para
     * invalidar tokens JWT), entonces SÍ agregarías:
     *
     * suspend fun logout(): Result<Boolean>
     *
     * Pero en este proyecto, el logout solo limpia DataStore local.
     */
}