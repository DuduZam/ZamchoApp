package com.dutech.kioskoauthmanager.ui.navigation

/**
 * Sealed class que representa los diferentes tipos de elementos en el NavigationDrawer.
 *
 * Permite tener dos tipos de elementos:
 * - Seccion: Un título que agrupa opciones relacionadas
 * - Opcion: Una opción clickeable que puede navegar a una ruta
 */
sealed class DrawerElemento {
    /**
     * Elemento de sección (título/header de grupo).
     *
     * @param titulo El texto del título de la sección
     */
    data class Seccion(val titulo: String) : DrawerElemento()

    /**
     * Elemento de opción (item navegable).
     *
     * @param titulo El texto de la opción
     * @param ruta La ruta de navegación
     */
    data class Opcion(val titulo: String, val ruta: String? = null) : DrawerElemento()
}

/**
 * Contenido del NavigationDrawer con diseño moderno y emojis.
 *
 * Organización:
 * - 💰 Ventas (Registrar, Historial)
 * - 📦 Inventario (Productos, Categorías)
 * - 📊 Reportes (Ventas, Productos)
 * - 🔍 Auditoría (Historial de Actividad)
 */
val drawerContenido = listOf(
    // ==================== SECCIÓN: VENTAS ====================
    DrawerElemento.Seccion("💰 Ventas"),
    DrawerElemento.Opcion(
        titulo = "Registrar Venta",
        ruta = Pantallas.GrafoVentas.RegistrarVenta.ruta
    ),
    DrawerElemento.Opcion(
        titulo = "Historial de Ventas",
        ruta = Pantallas.GrafoVentas.HistorialVentas.ruta
    ),

    // ==================== SECCIÓN: INVENTARIO ====================
    DrawerElemento.Seccion("📦 Inventario"),
    DrawerElemento.Opcion(
        titulo = "Gestionar Productos",
        ruta = Pantallas.GrafoInventario.ListarProductos.ruta
    ),
    DrawerElemento.Opcion(
        titulo = "Gestionar Categorías",
        ruta = Pantallas.GrafoInventario.ListarCategoria.ruta
    ),

    // ==================== SECCIÓN: REPORTES ====================
    DrawerElemento.Seccion("📊 Reportes"),
    DrawerElemento.Opcion(
        titulo = "Análisis de Ventas",
        ruta = Pantallas.GrafoReportes.ReporteVentas.ruta
    ),
    DrawerElemento.Opcion(
        titulo = "Análisis de Productos",
        ruta = Pantallas.GrafoReportes.ReporteProductos.ruta
    ),

    // ==================== SECCIÓN: AUDITORÍA ====================
    DrawerElemento.Seccion("🔍 Auditoría"),
    DrawerElemento.Opcion(
        titulo = "Historial de Actividad",
        ruta = Pantallas.GrafoAuditoria.HistorialAuditoria.ruta
    )
)