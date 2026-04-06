package com.dutech.kioskoauthmanager.domain.usecase.Venta

import com.dutech.kioskoauthmanager.domain.model.Venta
import com.dutech.kioskoauthmanager.domain.repository.VentaRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * Caso de uso para listar todas las ventas de un día específico.
 *
 * Este UseCase valida la fecha de entrada y obtiene todas las ventas
 * registradas en esa fecha a través del repository.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan repositories pero NO conocen detalles de implementación.
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: obtener ventas de un día específico.
 *
 * @param ventaRepository Repository para operaciones de ventas
 */
class ListarVentasDiaUseCase(
    private val ventaRepository: VentaRepository
) {

    /**
     * Ejecuta la consulta para obtener todas las ventas de un día.
     *
     * Pasos que realiza:
     * 1. Valida que la fecha tenga el formato correcto
     * 2. Consulta las ventas del día a través del repository
     * 3. Ordena las ventas por hora (más recientes primero)
     * 4. Retorna el resultado
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @param fecha Fecha en formato "YYYY-MM-DD" (obligatorio)
     * @return Result<List<Venta>> - Success con la lista de ventas o Failure con error
     */
    suspend operator fun invoke(fecha: String): Result<List<Venta>> {
        // ==================== VALIDACIÓN DE FECHA ====================

        // Validamos que la fecha no esté vacía
        if (fecha.isBlank()) {
            return Result.failure(
                Exception("La fecha no puede estar vacía")
            )
        }

        // Validamos el formato de la fecha (YYYY-MM-DD)
        try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            LocalDate.parse(fecha, formatter)
        } catch (e: DateTimeParseException) {
            return Result.failure(
                Exception("La fecha debe tener el formato YYYY-MM-DD (Ej: 2025-01-17)")
            )
        }

        // ==================== CONSULTA EN EL SERVIDOR ====================

        // Ejecutamos la consulta a través del repository
        val resultado = ventaRepository.listarVentasDia(fecha)

        // Procesamos la lista si la consulta fue exitosa
        return when {
            resultado.isSuccess -> {
                val ventas = resultado.getOrNull() ?: emptyList()

                // Ordenamos por hora (más recientes primero)
                val ventasOrdenadas = ventas.sortedByDescending { it.horaVenta }

                Result.success(ventasOrdenadas)
            }
            resultado.isFailure -> {
                resultado // Propagamos el error tal cual
            }
            else -> {
                Result.failure(Exception("Estado inesperado al listar ventas"))
            }
        }
    }

    /**
     * Variante que obtiene las ventas del día actual.
     *
     * @return Result<List<Venta>> - Success con la lista de ventas de hoy o Failure con error
     */
    suspend fun invocarHoy(): Result<List<Venta>> {
        val fechaHoy = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        return invoke(fechaHoy)
    }

    /**
     * Variante que filtra ventas por estado.
     *
     * @param fecha Fecha en formato "YYYY-MM-DD"
     * @param estado Estado a filtrar (0=Pendiente, 1=En preparación, 2=Listo, 3=Cancelado)
     * @return Result<List<Venta>> - Success con las ventas filtradas o Failure con error
     */
    suspend fun invocarPorEstado(fecha: String, estado: Int): Result<List<Venta>> {
        val resultado = invoke(fecha)

        return when {
            resultado.isSuccess -> {
                val ventas = resultado.getOrNull() ?: emptyList()
                val ventasFiltradas = ventas.filter { it.estado == estado }
                Result.success(ventasFiltradas)
            }
            resultado.isFailure -> {
                resultado
            }
            else -> {
                Result.failure(Exception("Estado inesperado al filtrar ventas"))
            }
        }
    }
}