package com.dutech.kioskoauthmanager.domain.usecase.Venta

import com.dutech.kioskoauthmanager.domain.model.EstadoVenta
import com.dutech.kioskoauthmanager.domain.model.Venta
import com.dutech.kioskoauthmanager.domain.repository.VentaRepository

/**
 * Caso de uso para actualizar el estado de una venta.
 *
 * Este UseCase valida los datos de entrada y actualiza el estado
 * de una venta en el sistema a través del repository.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Contienen la lógica de negocio y validaciones.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: ejecutar el flujo completo
 * de actualización de estado con sus validaciones.
 *
 * @param ventaRepository Repository para operaciones de ventas
 */
class ActualizarEstadoVentaUseCase(
    private val ventaRepository: VentaRepository
) {

    /**
     * Ejecuta el flujo completo de actualización de estado de una venta.
     *
     * Pasos que realiza:
     * 1. Valida que el ID de la venta sea válido
     * 2. Valida que el nuevo estado sea válido
     * 3. Valida que se proporcione razón si se está cancelando
     * 4. Actualiza el estado en el servidor a través del repository
     * 5. Retorna el resultado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param idVenta ID de la venta a actualizar (obligatorio)
     * @param nuevoEstado Nuevo estado de la venta (obligatorio)
     * @param idDueno ID del dueño que actualiza (opcional)
     * @param razonCancelado Razón de cancelación (obligatorio solo si estado = 3)
     * @return Result<Venta> - Success con la venta actualizada o Failure con error
     */
    suspend operator fun invoke(
        idVenta: Int,
        nuevoEstado: Int,
        idDueno: Int? = null,
        razonCancelado: String? = null
    ): Result<Venta> {
        // ==================== VALIDACIÓN DE IDs ====================

        // Validamos que el ID de la venta sea válido
        if (idVenta <= 0) {
            return Result.failure(
                Exception("El ID de la venta debe ser mayor a 0")
            )
        }

        // ==================== VALIDACIÓN DE ESTADO ====================

        // Validamos que el nuevo estado sea válido
        if (nuevoEstado !in 0..3) {
            return Result.failure(
                Exception("El estado debe ser 0 (Pendiente), 1 (En preparación), 2 (Listo) o 3 (Cancelado)")
            )
        }

        // ==================== VALIDACIÓN DE CANCELACIÓN ====================

        // Si se está cancelando, validamos que se proporcione una razón
        if (nuevoEstado == EstadoVenta.CANCELADO) {
            if (razonCancelado.isNullOrBlank()) {
                return Result.failure(
                    Exception("Debe proporcionar una razón para cancelar la venta")
                )
            }

            if (razonCancelado.length < 5) {
                return Result.failure(
                    Exception("La razón de cancelación debe tener al menos 5 caracteres")
                )
            }

            if (razonCancelado.length > 200) {
                return Result.failure(
                    Exception("La razón de cancelación no puede tener más de 200 caracteres")
                )
            }
        }

        // ==================== ACTUALIZACIÓN EN EL SERVIDOR ====================

        // Ejecutamos la actualización a través del repository
        return ventaRepository.actualizarEstadoVenta(
            idVenta = idVenta,
            nuevoEstado = nuevoEstado,
            idDueno = idDueno,
            razonCancelado = razonCancelado?.trim()
        )
    }
}