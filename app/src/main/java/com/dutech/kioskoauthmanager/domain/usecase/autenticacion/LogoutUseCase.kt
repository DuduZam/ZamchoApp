package com.dutech.kioskoauthmanager.domain.usecase.autenticacion

import com.dutech.kioskoauthmanager.domain.repository.SessionRepository

/**
 * Caso de uso para cerrar sesión (logout).
 *
 * Este UseCase representa la acción del usuario de cerrar sesión en la aplicación.
 * Se encarga de limpiar todos los datos de sesión guardados localmente.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * NO conocen sobre DataStore, Proto, ni detalles de implementación.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: ejecutar el flujo completo de logout.
 *
 * @param sessionRepository Repository para manejar la sesión local
 */
class LogoutUseCase(
    private val sessionRepository: SessionRepository
) {

    /**
     * Ejecuta el flujo completo de logout.
     *
     * Pasos que realiza:
     * 1. Limpia la sesión guardada en DataStore
     * 2. Retorna el resultado de la operación
     *
     * Esta función es suspend porque realiza operaciones de I/O (escritura a disco).
     * Debe llamarse desde una coroutine.
     *
     * Casos de uso:
     * - Usuario presiona botón "Cerrar Sesión"
     * - Usuario elimina su cuenta (después de eliminar_dueno exitoso)
     * - Sesión expirada (si implementas validación de tiempo)
     *
     * @return Result<Unit> - Success si se cerró correctamente, Failure si hubo error
     */
    suspend operator fun invoke(): Result<Unit> {
        return try {
            // Limpiamos la sesión guardada en DataStore
            // Esto establece todos los campos al valor por defecto (vacíos)
            sessionRepository.cerrarSesion()

            // Retornamos éxito
            // Unit indica que la operación se completó sin retornar datos
            Result.success(Unit)

        } catch (e: Exception) {
            // Si ocurre un error al limpiar la sesión (poco probable),
            // lo capturamos y retornamos el error
            Result.failure(
                Exception("Error al cerrar sesión: ${e.message}", e)
            )
        }
    }

    /**
     * Ejemplo de uso desde un ViewModel:
     *
     * viewModelScope.launch {
     *     when (val resultado = logoutUseCase()) {
     *         is Result.Success -> {
     *             // Sesión cerrada exitosamente
     *             navegarALogin()
     *         }
     *         is Result.Failure -> {
     *             // Error al cerrar sesión (muy poco probable)
     *             val mensaje = resultado.exceptionOrNull()?.message
     *             mostrarError(mensaje)
     *         }
     *     }
     * }
     */
}