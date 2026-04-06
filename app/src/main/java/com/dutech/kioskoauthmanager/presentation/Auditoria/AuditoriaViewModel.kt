package com.dutech.kioskoauthmanager.presentation.Auditoria

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dutech.kioskoauthmanager.domain.model.Auditoria
import com.dutech.kioskoauthmanager.domain.model.TablaAuditoria
import com.dutech.kioskoauthmanager.domain.model.TipoAccionAuditoria
import com.dutech.kioskoauthmanager.domain.usecase.Auditoria.ObtenerAccionesDuenoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONException
import org.json.JSONObject

/**
 * ViewModel para la pantalla de auditoría.
 *
 * Este ViewModel maneja:
 * - Carga de acciones de auditoría del dueño
 * - Filtrado por tipo de acción
 * - Filtrado por tabla afectada
 * - Parseo de detalles JSON a formato legible
 * - Estados de carga, éxito y error
 *
 * Clean Architecture: Los ViewModels pertenecen a la capa de PRESENTACIÓN.
 * Se comunican con la capa de dominio a través de UseCases.
 *
 * @param obtenerAccionesDuenoUseCase UseCase para obtener acciones de auditoría
 */
class AuditoriaViewModel(
    private val obtenerAccionesDuenoUseCase: ObtenerAccionesDuenoUseCase
) : ViewModel() {

    // ==================== ESTADOS ====================

    /**
     * Estado de la lista de auditorías (todas sin filtrar).
     */
    private val _auditorias = MutableStateFlow<List<Auditoria>>(emptyList())
    val auditorias: StateFlow<List<Auditoria>> = _auditorias.asStateFlow()

    /**
     * Estado de la lista filtrada (la que se muestra en UI).
     */
    private val _auditoriasVisibles = MutableStateFlow<List<Auditoria>>(emptyList())
    val auditoriasVisibles: StateFlow<List<Auditoria>> = _auditoriasVisibles.asStateFlow()

    /**
     * Estado de carga.
     */
    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando.asStateFlow()

    /**
     * Estado de error.
     */
    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    /**
     * Filtro de tipo de acción actual.
     */
    private val _filtroTipo = MutableStateFlow(TipoAccionAuditoria.TODAS)
    val filtroTipo: StateFlow<TipoAccionAuditoria> = _filtroTipo.asStateFlow()

    /**
     * Filtro de tabla actual.
     */
    private val _filtroTabla = MutableStateFlow(TablaAuditoria.TODAS)
    val filtroTabla: StateFlow<TablaAuditoria> = _filtroTabla.asStateFlow()

    // ==================== MÉTODOS PÚBLICOS ====================

    /**
     * Carga las acciones de auditoría de un dueño.
     *
     * @param idDueno ID del dueño
     */
    fun cargarAcciones(idDueno: Int) {
        viewModelScope.launch {
            _estaCargando.value = true
            _mensajeError.value = null

            val resultado = obtenerAccionesDuenoUseCase(idDueno)

            when {
                resultado.isSuccess -> {
                    val acciones = resultado.getOrNull() ?: emptyList()
                    _auditorias.value = acciones
                    aplicarFiltros()
                }
                resultado.isFailure -> {
                    val error = resultado.exceptionOrNull()
                    _mensajeError.value = error?.message ?: "Error al cargar auditorías"
                }
            }

            _estaCargando.value = false
        }
    }

    /**
     * Recarga las acciones.
     *
     * @param idDueno ID del dueño
     */
    fun recargarAcciones(idDueno: Int) {
        cargarAcciones(idDueno)
    }

    /**
     * Cambia el filtro de tipo de acción.
     *
     * @param tipo Nuevo tipo de filtro
     */
    fun cambiarFiltroTipo(tipo: TipoAccionAuditoria) {
        _filtroTipo.value = tipo
        aplicarFiltros()
    }

    /**
     * Cambia el filtro de tabla.
     *
     * @param tabla Nueva tabla de filtro
     */
    fun cambiarFiltroTabla(tabla: TablaAuditoria) {
        _filtroTabla.value = tabla
        aplicarFiltros()
    }

    /**
     * Limpia todos los filtros.
     */
    fun limpiarFiltros() {
        _filtroTipo.value = TipoAccionAuditoria.TODAS
        _filtroTabla.value = TablaAuditoria.TODAS
        aplicarFiltros()
    }

    /**
     * Limpia el mensaje de error.
     */
    fun limpiarError() {
        _mensajeError.value = null
    }

    // ==================== MÉTODOS PRIVADOS ====================

    /**
     * Aplica los filtros actuales a la lista de auditorías.
     */
    private fun aplicarFiltros() {
        var resultado = _auditorias.value

        // Aplicamos filtro de tipo
        resultado = obtenerAccionesDuenoUseCase.filtrarPorTipo(
            auditorias = resultado,
            tipo = _filtroTipo.value
        )

        // Aplicamos filtro de tabla
        resultado = obtenerAccionesDuenoUseCase.filtrarPorTabla(
            auditorias = resultado,
            tabla = _filtroTabla.value
            //tipo = _filtroTabla.value
        )

        _auditoriasVisibles.value = resultado
    }

    // ==================== UTILIDADES DE PARSEO JSON ====================

    /**
     * Parsea el detalle JSON de una auditoría y lo convierte a un formato legible.
     *
     * Ejemplos de entrada:
     * - {"cambios":{"Nombre":"Juan → Pedro"},"usuario":"Pedro Gomez"}
     * - {"Producto":"Papas Fritas","Precio":"15.00 Bs.","usuario":"Juan Perez"}
     *
     * @param detalle String JSON con los detalles
     * @return Lista de pares (clave, valor) para mostrar en UI
     */
    fun parsearDetalle(detalle: String?): List<Pair<String, String>> {
        if (detalle.isNullOrBlank()) return emptyList()

        return try {
            val resultado = mutableListOf<Pair<String, String>>()
            val json = JSONObject(detalle)

            // Si tiene campo "cambios", procesamos ese objeto especialmente
            if (json.has("cambios")) {
                val cambios = json.getJSONObject("cambios")
                val keys = cambios.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = cambios.getString(key)
                    resultado.add(key to value)
                }
            }

            // Procesamos los demás campos (excluyendo "usuario" que ya se muestra aparte)
            val keysGenerales = json.keys()
            while (keysGenerales.hasNext()) {
                val key = keysGenerales.next()
                if (key != "cambios" && key != "usuario" && key != "nota") {
                    val value = json.getString(key)
                    resultado.add(key to value)
                }
            }

            // Agregamos la nota al final si existe
            if (json.has("nota")) {
                resultado.add("Nota" to json.getString("nota"))
            }

            resultado
        } catch (e: JSONException) {
            // Si falla el parseo, retornamos el detalle completo como un solo campo
            listOf("Detalle" to detalle)
        }
    }

    /**
     * Obtiene el usuario del detalle JSON (si existe).
     *
     * @param detalle String JSON con los detalles
     * @return Nombre del usuario o null si no existe
     */
    fun obtenerUsuarioDelDetalle(detalle: String?): String? {
        if (detalle.isNullOrBlank()) return null

        return try {
            val json = JSONObject(detalle)
            if (json.has("usuario")) {
                json.getString("usuario")
            } else {
                null
            }
        } catch (e: JSONException) {
            null
        }
    }

    // ==================== ESTADÍSTICAS ====================

    /**
     * Obtiene estadísticas de las auditorías.
     */
    fun obtenerEstadisticas(): EstadisticasAuditoria {
        val total = _auditorias.value.size
        val criticas = obtenerAccionesDuenoUseCase.contarAccionesCriticas(_auditorias.value)
        val sistema = obtenerAccionesDuenoUseCase.contarAccionesSistema(_auditorias.value)
        val usuario = total - sistema

        return EstadisticasAuditoria(
            total = total,
            accionesCriticas = criticas,
            accionesSistema = sistema,
            accionesUsuario = usuario
        )
    }
}

/**
 * Data class para las estadísticas de auditoría.
 */
data class EstadisticasAuditoria(
    val total: Int,
    val accionesCriticas: Int,
    val accionesSistema: Int,
    val accionesUsuario: Int
)