package com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria

import com.dutech.kioskoauthmanager.domain.model.Categoria
import com.dutech.kioskoauthmanager.domain.repository.CategoriaRepository

/**
 * Caso de uso para crear una nueva categoría.
 *
 * Este UseCase valida los datos de entrada y crea una nueva categoría
 * en el sistema a través del repository.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Contienen la lógica de negocio y validaciones.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: ejecutar el flujo completo
 * de creación de una categoría con sus validaciones.
 *
 * @param categoriaRepository Repository para operaciones de categorías
 */
class CrearCategoriaUseCase(
    private val categoriaRepository: CategoriaRepository
) {

    /**
     * Ejecuta el flujo completo de creación de una categoría.
     *
     * Pasos que realiza:
     * 1. Valida que el nombre no esté vacío
     * 2. Valida que el nombre tenga una longitud adecuada
     * 3. Valida que el ID del dueño sea válido
     * 4. Crea la categoría en el servidor a través del repository
     * 5. Retorna el resultado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param nombre Nombre de la categoría (obligatorio)
     * @param idDueno ID del dueño que crea la categoría (obligatorio)
     * @return Result<Categoria> - Success con la categoría creada o Failure con error
     */
    suspend operator fun invoke(nombre: String, idDueno: Int): Result<Categoria> {
        // ==================== VALIDACIÓN DE ENTRADA ====================

        // Validamos que el nombre no esté vacío
        if (nombre.isBlank()) {
            return Result.failure(
                Exception("El nombre de la categoría no puede estar vacío")
            )
        }

        // Validamos la longitud del nombre (mínimo 2 caracteres, máximo 50)
        if (nombre.length < 2) {
            return Result.failure(
                Exception("El nombre debe tener al menos 2 caracteres")
            )
        }

        if (nombre.length > 50) {
            return Result.failure(
                Exception("El nombre no puede tener más de 50 caracteres")
            )
        }

        // Validamos que el ID del dueño sea válido
        if (idDueno <= 0) {
            return Result.failure(
                Exception("El ID del dueño debe ser mayor a 0")
            )
        }

        // ==================== CREACIÓN EN EL SERVIDOR ====================

        // Limpiamos el nombre (trim) antes de enviarlo
        val nombreLimpio = nombre.trim()

        // Ejecutamos la creación a través del repository
        return categoriaRepository.crearCategoria(
            nombre = nombreLimpio,
            idDueno = idDueno
        )
    }
}