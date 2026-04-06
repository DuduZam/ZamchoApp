package com.dutech.kioskoauthmanager.data.repository

import com.dutech.kioskoauthmanager.data.mapper.toDomain
import com.dutech.kioskoauthmanager.data.remote.datasource.RemoteDataSource
import com.dutech.kioskoauthmanager.domain.model.DuenoSession
import com.dutech.kioskoauthmanager.domain.repository.AutenticacionRepository

/**
 * Implementación del repositorio de autenticación.
 *
 * Esta clase implementa la interfaz AutenticacionRepository y actúa como intermediario
 * entre la capa de dominio y la capa de datos remota (GraphQL).
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * Coordina entre el DataSource remoto y convierte los datos usando mappers.
 *
 * SOLID - Single Responsibility:
 * Solo se encarga de comunicarse con el servidor para autenticación.
 * NO persiste datos localmente (eso es responsabilidad de SessionRepository).
 *
 * @param remoteDataSource Fuente de datos remota (Apollo) inyectada
 */
class AutenticacionRepositoryImpl(
    private val remoteDataSource: RemoteDataSource
) : AutenticacionRepository {

    /**
     * Intenta autenticar al usuario con el servidor.
     *
     * Flujo de la función:
     * 1. Llama al RemoteDataSource para ejecutar la mutación login
     * 2. Si es exitoso, transforma LoginMutation.Data.Login a DuenoSession
     * 3. Retorna Result<DuenoSession> para que el UseCase/ViewModel lo maneje
     *
     * Esta función NO guarda la sesión localmente.
     * El UseCase o ViewModel debe llamar a SessionRepository.guardarSesion()
     * si el login es exitoso.
     *
     * @param correo El correo electrónico del usuario
     * @param contrasena La contraseña del usuario
     * @return Result<DuenoSession> - Success con la sesión o Failure con error
     */
    override suspend fun login(correo: String, contrasena: String): Result<DuenoSession> {
        // Ejecutamos la mutación de login a través del RemoteDataSource
        // Verificamos si la petición al servidor fue exitosa
        val resultado = remoteDataSource.ejecutarLogin(
            correo = correo,
            contrasena = contrasena
        )

        // Verificamos si la petición al servidor fue exitosa
        return when {
            resultado.isSuccess -> {
                // Obtenemos los datos de la respuesta
                val data = resultado.getOrNull()

                if (data != null) {
                    // Extraemos el objeto login de la respuesta
                    val loginData = data.login

                    // Convertimos LoginMutation.Data.Login a DuenoSession usando el mapper
                    val duenoSession = loginData.toDomain()

                    // Retornamos éxito con la sesión convertida
                    Result.success(duenoSession)
                } else {
                    // Caso poco probable: resultado exitoso pero sin datos
                    Result.failure(
                        Exception("La respuesta del servidor no contiene datos")
                    )
                }
            }
            resultado.isFailure -> {
                // Si hubo un error, lo propagamos
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido en el login")

                Result.failure(exception)
            }
            else -> {
                // Caso por defecto (no debería llegar aquí)
                Result.failure(
                    Exception("Estado inesperado en la respuesta del servidor")
                )
            }
        }
    }

    /**
     * Ejemplo de cómo manejar el resultado en el ViewModel:
     *
     * viewModelScope.launch {
     *     when (val resultado = autenticacionRepository.login(email, password)) {
     *         is Result.Success -> {
     *             val session = resultado.getOrNull()!!
     *             sessionRepository.guardarSesion(session)
     *             navegarAHome()
     *         }
     *         is Result.Failure -> {
     *             val error = resultado.exceptionOrNull()?.message
     *             mostrarError(error)
     *         }
     *     }
     * }
     */
}