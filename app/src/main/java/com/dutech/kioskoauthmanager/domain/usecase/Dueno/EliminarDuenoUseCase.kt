package com.dutech.kioskoauthmanager.domain.usecase.Dueno

import com.dutech.kioskoauthmanager.domain.repository.PerfilRepository
import com.dutech.kioskoauthmanager.domain.repository.SessionRepository

/**
 * Caso de uso para eliminar un dueño.
 *
 * Los UseCases representan las acciones/intenciones del usuario en la aplicación.
 * Maneja la eliminación del dueño en el servidor y sincroniza la sesión local.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan múltiples repositories y contienen la lógica de negocio.
 *
 * @param perfilRepository Repositorio para operaciones relacionadas con el perfil
 * @param sessionRepository Repositorio para operaciones relacionadas con la sesión
 */
class EliminarDuenoUseCase(
    private val perfilRepository: PerfilRepository,
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke(idDueno: Int): Result<Boolean> {
        // Validamos que el ID sea válido
        if (idDueno <= 0) {
            return Result.failure(
                Exception("El ID del dueño debe ser mayor a 0")
            )
        }

        // Ejecutamos la eliminación a través del repository
        val resultadoEliminacion = perfilRepository.eliminarDueno(idDueno)

        // ==================== SINCRONIZACIÓN DE SESIÓN LOCAL ====================
        return when {
            resultadoEliminacion.isSuccess -> {
                // Si la eliminación fue exitosa, intentamos eliminar la sesión
                try {
                    sessionRepository.cerrarSesion()
                    Result.success(true)
                } catch (e: Exception) {
                    println("Advertencia: No se pudo eliminar la cuenta: ${e.message}")
                    Result.success(true)
                }
            }
            resultadoEliminacion.isFailure -> {
                // Si la actualización falló, propagamos el error
                val exception = resultadoEliminacion.exceptionOrNull()
                    ?: Exception("Error desconocido al eliminar el dueño")

                Result.failure(exception)
            }
            else -> {
                // Caso por defecto (no debería llegar aquí)
                Result.failure(
                    Exception("Estado inesperado durante la eliminación")
                )
            }
        }
    }
}