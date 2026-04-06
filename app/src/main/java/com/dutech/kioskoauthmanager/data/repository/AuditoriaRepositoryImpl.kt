package com.dutech.kioskoauthmanager.data.repository

import com.dutech.kioskoauthmanager.data.mapper.toDomain
import com.dutech.kioskoauthmanager.data.remote.datasource.RemoteDataSource
import com.dutech.kioskoauthmanager.domain.model.Auditoria
import com.dutech.kioskoauthmanager.domain.repository.AuditoriaRepository

/**
 * Implementación del repositorio de auditoría.
 *
 * Esta clase implementa la interfaz AuditoriaRepository y actúa como intermediario
 * entre la capa de dominio y la capa de datos remota (GraphQL).
 *
 * Clean Architecture: Esta clase pertenece a la capa de DATA.
 * Coordina entre el DataSource remoto y convierte los datos usando mappers.
 *
 * SOLID - Single Responsibility:
 * Solo se encarga de comunicarse con el servidor para operaciones de auditoría.
 *
 * @paam remoteDataSource Fuente de datos remota (Apollo) inyectada
 */
class AuditoriaRepositoryImpl(
    private val remoteDataSource: RemoteDataSource
) : AuditoriaRepository {

    /**
     * Obtiene todas las acciones realizadas por un dueño específico.
     *
     * Flujo:
     * 1. Ejecuta la query accionesDueno a través del RemoteDataSource
     * 2. Transforma cada item de la lista GraphQL a modelo de dominio
     * 3. Ordena las auditorías por fecha descendente (más recientes primero)
     * 4. Retorna Result<List<Auditoria>>
     *
     * @param idDueno ID del dueño del cual se quieren obtener las acciones
     * @return Result<List<Auditoria>> - Success con la lista o Failure con error
     */
    override suspend fun obtenerAccionesDueno(idDueno: Int): Result<List<Auditoria>> {
        val resultado = remoteDataSource.ejecutarAccionesDueno(idDueno)

        return when {
            resultado.isSuccess -> {
                val data = resultado.getOrNull()

                if (data != null) {
                    // Convertimos la lista de GraphQL a lista de dominio
                    val auditorias = data.accionesDueno.map { it.toDomain() }

                    // Ordenamos por fecha descendente (más recientes primero)
                    // Nota: El backend ya debería enviarlas ordenadas, pero lo hacemos por seguridad
                    val auditoriasOrdenadas = auditorias.sortedByDescending { it.fecha }

                    Result.success(auditoriasOrdenadas)
                } else {
                    Result.failure(Exception("La respuesta del servidor no contiene datos"))
                }
            }
            resultado.isFailure -> {
                val exception = resultado.exceptionOrNull()
                    ?: Exception("Error desconocido al obtener auditorías")
                Result.failure(exception)
            }
            else -> {
                Result.failure(Exception("Estado inesperado en la respuesta del servidor"))
            }
        }
    }
}