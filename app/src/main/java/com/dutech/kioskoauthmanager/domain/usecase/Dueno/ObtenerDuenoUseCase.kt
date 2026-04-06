package com.dutech.kioskoauthmanager.domain.usecase.Dueno

import com.dutech.kioskoauthmanager.domain.model.Dueno
import com.dutech.kioskoauthmanager.domain.repository.PerfilRepository

/**
 * Caso de uso para obtener los datos completos del dueño.
 *
 * Los UseCases representan las acciones/intenciones del usuario en la aplicación.
 * Este UseCase específicamente obtiene todos los datos del perfil del dueño.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan repositories pero NO conocen detalles de implementación (GraphQL, etc).
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: obtener los datos del dueño.
 *
 * @param perfilRepository Repository para obtener datos del perfil
 */
class ObtenerDuenoUseCase(
    private val perfilRepository: PerfilRepository
) {

    /**
     * Ejecuta la consulta para obtener los datos del dueño.
     *
     * Pasos que realiza:
     * 1. Valida que el ID del dueño sea válido (mayor a 0)
     * 2. Consulta al servidor a través del PerfilRepository
     * 3. Retorna el resultado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param idDueno El ID del dueño a consultar
     * @return Result<Dueno> - Success con los datos o Failure con error
     */
    suspend operator fun invoke(idDueno: Int): Result<Dueno> {
        // ==================== VALIDACIÓN DE ENTRADA ====================

        // Validamos que el ID sea válido
        if (idDueno <= 0) {
            return Result.failure(
                Exception("El ID del dueño debe ser mayor a 0")
            )
        }

        // ==================== CONSULTA AL SERVIDOR ====================

        // Ejecutamos la consulta a través del repository
        return perfilRepository.obtenerDueno(idDueno)

        // El repository ya maneja todos los errores y conversiones,
        // por lo que simplemente retornamos su resultado
    }
}