package com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto

import com.dutech.kioskoauthmanager.domain.model.Producto
import com.dutech.kioskoauthmanager.domain.repository.ProductoRepository

/**
 * Caso de uso para listar todos los productos NO eliminados.
 *
 * Este UseCase obtiene todos los productos del sistema que están
 * marcados NO eliminados. Estos productos son los que
 * se muestran en la pantalla de Productos.
 *
 * Clean Architecture: Los UseCases pertenecen a la capa de DOMINIO.
 * Orquestan repositories pero NO conocen detalles de implementación (GraphQL, etc).
 *
 * SOLID - Single Responsibility Principle:
 * Este UseCase tiene UNA sola responsabilidad: obtener la lista de productos.
 *
 * @param productoRepository Repository para operaciones de productos
 */
class ListarProductosUseCase(
    private val productoRepository: ProductoRepository
) {

    /**
     * Ejecuta la consulta para obtener todos los productos NO eliminados.
     *
     * Esta función no requiere validaciones complejas, simplemente
     * delega la consulta al repository y opcionalmente ordena los resultados.
     *
     * Procesamiento adicional:
     * - Ordena los productos alfabéticamente por nombre
     * - Filtra solo los que están realmente disponibles (visible = true, eliminado = false)
     *
     * Esta función es suspend porque realiza operaciones de I/O (red).
     * Debe llamarse desde una coroutine.
     *
     * @return Result<List<Producto>> - Success con la lista de productos o Failure con error
     */
    suspend operator fun invoke(): Result<List<Producto>> {
        // Ejecutamos la consulta a través del repository
        val resultado = productoRepository.listarProductos()

        // Procesamos la lista si la consulta fue exitosa
        return when {
            resultado.isSuccess -> {
                val productos = resultado.getOrNull() ?: emptyList()

                // Filtramos para asegurar que solo estén los disponibles para la pantalla ListarProductosScreen
                val productosDisponibles = productos.filter { it.estaDisponibleParaCatalogo() }

                // Filtramos para asegurar que solo estén los disponibles para registrar una venta en el POS(FALTA IMPLEMENTAR)
                // val productosDisponibles = productos.filter { it.estaDisponibleParaVenta() }

                // Ordenamos alfabéticamente por nombre
                val productosOrdenados = productosDisponibles.sortedBy { it.nombre }

                Result.success(productosOrdenados)
            }
            resultado.isFailure -> {
                resultado // Propagamos el error tal cual
            }
            else -> {
                Result.failure(Exception("Estado inesperado al listar productos"))
            }
        }
    }

    /**
     * Variante que retorna los productos agrupados por categoría.
     *
     * Esta función ejecuta la misma consulta pero agrupa los resultados
     * por categoría para facilitar la presentación en la UI.
     *
     * @return Result<Map<Int, List<Producto>>> - Mapa donde la clave es idCategoria
     */
    suspend fun invocarAgrupadoPorCategoria(): Result<Map<Int, List<Producto>>> {
        val resultado = invoke()

        return when {
            resultado.isSuccess -> {
                val productos = resultado.getOrNull() ?: emptyList()

                // Agrupamos por categoría
                val productosAgrupados = productos.groupBy { it.idCategoria }

                Result.success(productosAgrupados)
            }
            resultado.isFailure -> {
                Result.failure(resultado.exceptionOrNull() ?: Exception("Error desconocido"))
            }
            else -> {
                Result.failure(Exception("Estado inesperado al agrupar productos"))
            }
        }
    }
}