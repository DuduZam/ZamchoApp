package com.dutech.kioskoauthmanager.domain.usecase.autenticacion

import com.dutech.kioskoauthmanager.domain.model.DuenoSession
import com.dutech.kioskoauthmanager.domain.repository.AutenticacionRepository
import com.dutech.kioskoauthmanager.domain.repository.SessionRepository

/**
 * Caso de uso para el login del usuario.
 *
 * Los UseCases representan las acciones/intenciones del usuario en la aplicación.
 * Coordinan múltiples repositories y contienen la lógica de negocio específica.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan repositories pero NO conocen detalles de implementación (GraphQL, DataStore, etc).
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: ejecutar el flujo completo de login.
 *
 * @param autenticacionRepository Repository para autenticar con el servidor
 * @param sessionRepository Repository para persistir la sesión localmente
 */
class LoginUseCase(
    private val autenticacionRepository: AutenticacionRepository,
    private val sessionRepository: SessionRepository
) {

    /**
     * Ejecuta el flujo completo de login.
     *
     * Pasos que realiza:
     * 1. Valida que las credenciales no estén vacías
     * 2. Intenta autenticar con el servidor (AutenticacionRepository)
     * 3. Si es exitoso, guarda la sesión localmente (SessionRepository)
     * 4. Retorna el resultado final
     *
     * Esta función es suspend porque realiza operaciones de I/O (red y disco).
     * Debe llamarse desde una coroutine.
     *
     * @param correo El correo electrónico del usuario
     * @param contrasena La contraseña del usuario
     * @return Result<DuenoSession> - Success si tod0 salió bien, Failure si hubo error
     */
    suspend operator fun invoke(
        correo: String,
        contrasena: String
    ): Result<DuenoSession> {
        // ==================== VALIDACIÓN DE ENTRADA ====================

        // Validamos que el correo no esté vacío
        if (correo.isBlank()) {
            return Result.failure(
                Exception("El correo no puede estar vacío")
            )
        }

        // Validamos que la contraseña no esté vacía
        if (contrasena.isBlank()) {
            return Result.failure(
                Exception("La contraseña no puede estar vacía")
            )
        }

        // Opcional: Validar formato de email
        if (!esEmailValido(correo)) {
            return Result.failure(
                Exception("El formato del correo no es válido")
            )
        }

        // ==================== AUTENTICACIÓN CON SERVIDOR ====================

        // Intentamos autenticar con el servidor
        val resultadoLogin = autenticacionRepository.login(
            correo = correo,
            contrasena = contrasena
        )

        // Verificamos si el login fue exitoso
        return when {
            resultadoLogin.isSuccess -> {
                // Obtenemos la sesión del resultado exitoso
                val session = resultadoLogin.getOrNull()

                if (session != null) {
                    // ==================== GUARDAR SESIÓN LOCAL ====================

                    try {
                        // Guardamos la sesión en DataStore para persistirla
                        sessionRepository.guardarSesion(session)

                        // Retornamos éxito con la sesión
                        Result.success(session)

                    } catch (e: Exception) {
                        // Si falla al guardar localmente, retornamos el error
                        // (el login fue exitoso pero no pudimos persistir)
                        Result.failure(
                            Exception("Login exitoso pero no se pudo guardar la sesión: ${e.message}", e)
                        )
                    }
                } else {
                    // Caso poco probable: resultado exitoso pero sin datos
                    Result.failure(
                        Exception("Login exitoso pero no se recibieron datos del usuario")
                    )
                }
            }
            resultadoLogin.isFailure -> {
                // Si el login falló, propagamos el error
                val exception = resultadoLogin.exceptionOrNull()
                    ?: Exception("Error desconocido durante el login")

                Result.failure(exception)
            }
            else -> {
                // Caso por defecto (no debería llegar aquí)
                Result.failure(
                    Exception("Estado inesperado durante el login")
                )
            }
        }
    }

    /**
     * Valida si un string tiene formato de email válido.
     *
     * Usa una expresión regular simple para validar el formato básico.
     * No es 100% exacta pero cubre la mayoría de casos comunes.
     *
     * @param email El email a validar
     * @return Boolean - true si el formato es válido, false si no
     */
    private fun esEmailValido(email: String): Boolean {
        // Patrón regex básico para emails
        // Ejemplo válido: usuario@dominio.com
        val patronEmail = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return patronEmail.matches(email)
    }

    /**
     * Ejemplo de uso desde un ViewModel:
     *
     * viewModelScope.launch {
     *     when (val resultado = loginUseCase(email, password)) {
     *         is Result.Success -> {
     *             val session = resultado.getOrNull()!!
     *             _estadoLogin.value = EstadoLogin.Exitoso(session)
     *             navegarAHome()
     *         }
     *         is Result.Failure -> {
     *             val mensaje = resultado.exceptionOrNull()?.message ?: "Error desconocido"
     *             _estadoLogin.value = EstadoLogin.Error(mensaje)
     *         }
     *     }
     * }
     */
}