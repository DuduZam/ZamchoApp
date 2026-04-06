package com.dutech.kioskoauthmanager.domain.usecase.Inventario.Producto

import com.dutech.kioskoauthmanager.domain.repository.ProductoRepository

/**
 * Caso de uso para obtener el ID del último producto registrado en el sistema.
 *
 * Este valor suele utilizarse para generar códigos internos o para predecir
 * el ID del siguiente producto a crear.
 *
 * Clean Architecture: Capa de DOMINIO.
 * SOLID - SRP: Solo tiene la responsabilidad de recuperar el último ID.
 *
 * @param productoRepository Repository para operaciones de productos
 */
class ObtenerProximoIdProductoUseCase(
    private val productoRepository: ProductoRepository
) {

    /**
     * Ejecuta la consulta para obtener el último ID correlativo.
     *
     * Al ser una consulta de solo lectura simple, no requiere validaciones
     * de entrada de datos, pero maneja la propagación de errores de red o servidor.
     *
     * @return Result<Int> - Success con el ID o Failure con la excepción correspondiente
     */
    suspend operator fun invoke(): Result<Int> {
        // Delegamos la operación al repository
        return productoRepository.proximoIdProducto()
    }
}