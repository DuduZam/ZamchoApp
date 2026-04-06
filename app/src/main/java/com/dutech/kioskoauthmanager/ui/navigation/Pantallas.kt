package com.dutech.kioskoauthmanager.ui.navigation

/**
 * Clase sellada que define todas las rutas de navegación del POS.
 *
 * Esta estructura organiza las pantallas en grafos anidados (nested navigation),
 * lo cual permite agrupar pantallas relacionadas y manejar la navegación de forma modular.
 *
 * Cada grafo tiene:
 * - Raiz: La ruta del módulo/grafo completo
 * - startDestination: La primera pantalla que se muestra al entrar al grafo
 * - Pantallas individuales dentro del grafo
 */
sealed class Pantallas(val ruta: String) {

    // ==================== GRAFO 1: AUTENTICACIÓN ====================

    /**
     * Grafo de autenticación que agrupa todas las pantallas relacionadas con login/registro.
     */
    sealed class GrafoAutenticacion(baseRuta: String) : Pantallas(baseRuta) {
        /**
         * Ruta raíz del grafo de autenticación.
         * Esta es la ruta del módulo completo.
         */
        data object Raiz : GrafoAutenticacion("grafo_autenticacion")

        /**
         * Pantalla de inicio de sesión.
         * Esta es la startDestination del grafo.
         */
        data object IniciarSesion : GrafoAutenticacion("iniciar_sesion")

        // Futuro: data object Registrarse : GrafoAutenticacion("registrarse")
    }

    // ==================== GRAFO 2: PERFIL ====================

    /**
     * Grafo de perfil que agrupa todas las pantallas relacionadas con el perfil del dueño.
     */
    sealed class GrafoPerfil(baseRuta: String) : Pantallas(baseRuta) {
        /**
         * Ruta raíz del grafo de perfil.
         */
        data object Raiz : GrafoPerfil("grafo_perfil")

        /**
         * Pantalla de detalles del perfil (muestra todos los datos del dueño).
         * Esta es la startDestination del grafo.
         */
        data object DetallesPerfil : GrafoPerfil("perfil_detalles")

        /**
         * Pantalla para modificar el perfil del dueño.
         */
        data object ModificarPerfil : GrafoPerfil("perfil_modificar")
    }

    // ==================== GRAFO 3: VENTAS ====================

    /**
     * Grafo de ventas que agrupa todas las pantallas relacionadas con las ventas del POS.
     */
    sealed class GrafoVentas(baseRuta: String) : Pantallas(baseRuta) {
        /**
         * Ruta raíz del grafo de ventas.
         */
        data object Raiz : GrafoVentas("grafo_ventas")

        /**
         * Pantalla de historial de ventas.
         * Esta es la startDestination del grafo (pantalla principal del POS).
         */
        data object HistorialVentas : GrafoVentas("ventas_historial")

        /**
         * Pantalla para registrar una nueva venta.
         */
        data object RegistrarVenta : GrafoVentas("ventas_registrar")

        /**
         * Pantalla de detalles de una venta específica.
         * Acepta el argumento {idVenta}.
         */
        data object DetalleVenta : GrafoVentas("ventas_detalle") {
            /**
             * Crea la ruta completa con el ID de la venta.
             *
             * @param idVenta ID de la venta a mostrar
             * @return Ruta completa: "ventas_detalle/123"
             */
            fun crearRuta(idVenta: Int) = "$ruta/$idVenta"
        }
    }

    // ==================== GRAFO 4: INVENTARIO Y CATEGORÍAS ====================

    /**
     * Grafo de inventario que agrupa todas las pantallas de productos y categorías.
     */
    sealed class GrafoInventario(baseRuta: String) : Pantallas(baseRuta) {
        /**
         * Ruta raíz del grafo de inventario.
         */
        data object Raiz : GrafoInventario("grafo_inventario")

        // --- Pantallas de Productos ---

        /**
         * Pantalla que lista todos los productos.
         * Esta es la startDestination del grafo.
         */
        data object ListarProductos : GrafoInventario("inventario_listar_productos")

        /**
         * Pantalla para crear un nuevo producto.
         */
        data object CrearProducto : GrafoInventario("inventario_crear_producto")

        /**
         * Pantalla para modificar un producto existente.
         * Acepta el argumento {idProducto}.
         */
        data object ModificarProducto : GrafoInventario("inventario_modificar_producto") {
            /**
             * Crea la ruta completa con el ID del producto.
             *
             * @param idProducto ID del producto a modificar
             * @return Ruta completa: "inventario_modificar_producto/123"
             */
            fun crearRuta(idProducto: Int) = "$ruta/$idProducto"
        }
        /**
         * Pantalla para modificar un producto existente.
         */
        //data object ModificarProducto : GrafoInventario("inventario_modificar_producto")

        // --- Pantallas de Categorías ---

        /**
         * Pantalla que lista todas las categorías.
         */
        data object ListarCategoria : GrafoInventario("inventario_listar_categoria")

        /**
         * Pantalla para crear una nueva categoría.
         */
        data object CrearCategoria : GrafoInventario("inventario_crear_categoria")

        /**
         * Pantalla para modificar una categoría existente.
         *
         * IMPORTANTE: Esta ruta acepta un argumento {idCategoria}.
         * Usa crearRuta(idCategoria) para navegar con el ID correcto.
         */
        data object ModificarCategoria : GrafoInventario("inventario_modificar_categoria") {
            /**
             * Crea la ruta completa con el ID de la categoría.
             *
             * @param idCategoria ID de la categoría a modificar
             * @return Ruta completa: "inventario_modificar_categoria/123"
             */
            fun crearRuta(idCategoria: Int) = "$ruta/$idCategoria"
        }
        /**
         * Pantalla para modificar una categoría existente.
         */
        // data object ModificarCategoria : GrafoInventario("inventario_modificar_categoria")
    }

    // ==================== GRAFO 5: REPORTES ====================

    /**
     * Grafo de reportes que agrupa todas las pantallas de análisis y reportes.
     */
    sealed class GrafoReportes(baseRuta: String) : Pantallas(baseRuta) {
        /**
         * Ruta raíz del grafo de reportes.
         */
        data object Raiz : GrafoReportes("grafo_reportes")

        /**
         * Pantalla de reporte de ventas.
         * Esta es la startDestination del grafo.
         */
        data object ReporteVentas : GrafoReportes("reporte_ventas")

        /**
         * Pantalla de reporte de productos.
         */
        data object ReporteProductos : GrafoReportes("reporte_productos")
    }

    // ==================== GRAFO 6: AUDITORÍA ====================

    /**
     * Grafo de auditoría que agrupa las pantallas de historial de acciones.
     */
    sealed class GrafoAuditoria(baseRuta: String) : Pantallas(baseRuta) {
        /**
         * Ruta raíz del grafo de auditoría.
         */
        data object Raiz : GrafoAuditoria("grafo_auditoria")

        /**
         * Pantalla de historial de auditoría.
         * Esta es la startDestination del grafo.
         */
        data object HistorialAuditoria : GrafoAuditoria("auditoria_historial")
    }
}