package com.dutech.kioskoauthmanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.dutech.kioskoauthmanager.di.RepositoryProvider
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ActualizarDuenoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.EliminarDuenoUseCase
import com.dutech.kioskoauthmanager.presentation.autenticacion.LoginScreen
import com.dutech.kioskoauthmanager.presentation.autenticacion.LoginViewModel
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ObtenerDuenoUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.CrearCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.EliminarCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ListarCategoriasUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ModificarCategoriaUseCase
import com.dutech.kioskoauthmanager.presentation.Auditoria.AuditoriaScreen
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.CategoriaViewModel
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.CategoriaViewModelFactory
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.CrearCategoriaScreen
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.ListarCategoriasScreen
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.ModificarCategoriaScreen
import com.dutech.kioskoauthmanager.presentation.Inventario.Producto.CrearProductoScreen
import com.dutech.kioskoauthmanager.presentation.Inventario.Producto.ListarProductosScreen
import com.dutech.kioskoauthmanager.presentation.Inventario.Producto.ModificarProductoScreen
import com.dutech.kioskoauthmanager.presentation.Reporte.ReporteProductosScreen
import com.dutech.kioskoauthmanager.presentation.Reporte.ReporteVentasScreen
import com.dutech.kioskoauthmanager.presentation.Venta.DetalleVentaScreen
import com.dutech.kioskoauthmanager.presentation.Venta.HistorialVentasScreen
import com.dutech.kioskoauthmanager.presentation.Venta.RegistrarVentaScreen
import com.dutech.kioskoauthmanager.presentation.Venta.VentaViewModel
import com.dutech.kioskoauthmanager.presentation.perfil.editprofile.EditProfileScreen
import com.dutech.kioskoauthmanager.presentation.perfil.editprofile.EditProfileViewModel
import com.dutech.kioskoauthmanager.presentation.perfil.editprofile.EditProfileViewModelFactory
import com.dutech.kioskoauthmanager.presentation.main.MainViewModel
import com.dutech.kioskoauthmanager.presentation.perfil.deleteprofile.DeleteProfileViewModel
import com.dutech.kioskoauthmanager.presentation.perfil.deleteprofile.DeleteProfileViewModelFactory
import com.dutech.kioskoauthmanager.presentation.perfil.profile.ProfileScreen
import com.dutech.kioskoauthmanager.presentation.perfil.profile.ProfileViewModel
import com.dutech.kioskoauthmanager.presentation.perfil.profile.ProfileViewModelFactory

/**
 * Composable que define la navegación de toda la aplicación con grafos anidados.
 *
 * Clean Architecture ✅:
 * - Esta función SOLO se encarga de definir rutas y pasar dependencias
 * - NO instancia UseCases ni Repositories directamente
 * - Todas las dependencias vienen del RepositoryProvider centralizado
 *
 * SOLID Principles ✅:
 * - Single Responsibility: Solo maneja navegación (rutas, argumentos)
 * - Dependency Inversion: Depende de RepositoryProvider (abstracción)
 * - Open/Closed: Nuevas pantallas se añaden sin modificar la estructura
 *
 * Esta función crea un NavHost que contiene todos los grafos de navegación:
 * - Grafo de Autenticación (Login)
 * - Grafo de Perfil (Detalles, Modificar)
 * - Grafo de Ventas (Registrar, Historial)
 * - Grafo de Inventario (Productos, Categorías)
 * - Grafo de Reportes (Ventas, Productos)
 * - Grafo de Auditoría (Historial de Actividad)
 *
 * @param navController Controlador de navegación
 * @param loginViewModel ViewModel para la pantalla de login
 * @param mainViewModel ViewModel principal que maneja la sesión
 * @param repositoryProvider Provider centralizado de dependencias (DI manual)
 * @param sesionActiva Indica si hay una sesión activa para decidir el destino inicial
 * @param modifier Modificador para aplicar padding y otros estilos
 */
@Composable
fun NavegacionPOS(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    mainViewModel : MainViewModel,
    repositoryProvider: RepositoryProvider,
    sesionActiva: Boolean,
    modifier: Modifier = Modifier
) {
    // Decidimos el destino inicial según si hay sesión activa
    val destinoInicial = if (sesionActiva) {
        // Si hay sesión, vamos al grafo de Ventas (pantalla principal del POS)
        Pantallas.GrafoVentas.Raiz.ruta
    } else {
        // Si no hay sesión, vamos al grafo de Autenticación (Login)
        Pantallas.GrafoAutenticacion.Raiz.ruta
    }

    // NavHost es el contenedor principal de navegación
    NavHost(
        navController = navController,
        startDestination = destinoInicial,
        modifier = modifier
    ) {

        // ==================== GRAFO 1: AUTENTICACIÓN ====================

        /**
         * Grafo de autenticación que contiene las pantallas de login/registro.
         *
         * Este grafo es independiente y solo se muestra cuando no hay sesión activa.
         */
        navigation(
            route = Pantallas.GrafoAutenticacion.Raiz.ruta,
            startDestination = Pantallas.GrafoAutenticacion.IniciarSesion.ruta
        ) {
            // Pantalla de inicio de sesión
            composable(Pantallas.GrafoAutenticacion.IniciarSesion.ruta) {
                LoginScreen(
                    viewModel = loginViewModel,
                    alLoginExitoso = {
                        // Al hacer login exitoso, navegamos al grafo de Ventas
                        // popUpTo limpia el back stack hasta la raíz
                        navController.navigate(Pantallas.GrafoVentas.Raiz.ruta) {
                            popUpTo(Pantallas.GrafoAutenticacion.Raiz.ruta) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            // Futuro: Pantalla de registro
            // composable(Pantallas.GrafoAutenticacion.Registrarse.ruta) { RegistrarseScreen() }
        }

        // ==================== GRAFO 2: PERFIL ====================

        /**
         * Grafo de perfil que contiene las pantallas de gestión del perfil del dueño.
         */
        navigation(
            route = Pantallas.GrafoPerfil.Raiz.ruta,
            startDestination = Pantallas.GrafoPerfil.DetallesPerfil.ruta
        ) {
            // Pantalla de detalles del perfil (muestra todos los datos del dueño)
            composable(Pantallas.GrafoPerfil.DetallesPerfil.ruta) {
                // Obtenemos la sesión actual del MainViewModel para saber el ID del dueño
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // 🔥 REFACTORIZACIÓN: Obtenemos ViewModels desde el Provider centralizado
                // Ya no instanciamos UseCases aquí - tod0 viene del RepositoryProvider

                val profileViewModel: ProfileViewModel = viewModel(
                    factory = repositoryProvider.profileViewModelFactory()
                )

                val deleteViewModel: DeleteProfileViewModel = viewModel(
                    factory = repositoryProvider.deleteProfileViewModelFactory()
                )

                // Mostramos la pantalla de perfil
                ProfileScreen(
                    navController = navController,
                    viewModel = profileViewModel,
                    idDueno = sesionActual.idDueno,
                    deleteViewModel = deleteViewModel
                )
            }

            // Pantalla para modificar el perfil
            composable(Pantallas.GrafoPerfil.ModificarPerfil.ruta) {
                // Obtenemos la sesión actual del MainViewModel para saber el ID del dueño
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // 🔥 REFACTORIZACIÓN: Factory centralizada
                val editProfileViewModel: EditProfileViewModel = viewModel(
                    factory = repositoryProvider.editProfileViewModelFactory()
                )

                // Mostramos la pantalla de editar perfil
                EditProfileScreen(
                    navController = navController,
                    viewModel = editProfileViewModel,
                    idDueno = sesionActual.idDueno
                )
            }
        }

        // ==================== GRAFO 3: VENTAS ====================

        /**
         * Grafo de ventas que contiene las pantallas de gestión de ventas del POS.
         * Este es el grafo principal cuando el usuario está autenticado.
         */
        navigation(
            route = Pantallas.GrafoVentas.Raiz.ruta,
            startDestination = Pantallas.GrafoVentas.HistorialVentas.ruta
        ) {

            // Pantalla de historial de ventas (pantalla principal del POS)
            composable(Pantallas.GrafoVentas.HistorialVentas.ruta) {
                // Obtenemos la sesión actual del MainViewModel
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // Mostramos la pantalla de historial
                HistorialVentasScreen(
                    navController = navController,
                    idDueno = sesionActual.idDueno
                )
            }

            // Pantalla para registrar una nueva venta
            composable(Pantallas.GrafoVentas.RegistrarVenta.ruta) {
                // Obtenemos la sesión actual del MainViewModel
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // Mostramos la pantalla de registrar venta
                RegistrarVentaScreen(
                    navController = navController,
                    // creado por gemini
                    // viewModel = ventaViewModel,
                    idDueno = sesionActual.idDueno
                )
            }

            // Pantalla de detalle de venta (con argumento idVenta)
            composable(
                route = "${Pantallas.GrafoVentas.DetalleVenta.ruta}/{idVenta}",
                arguments = listOf(
                    navArgument("idVenta") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { backStackEntry ->
                // Obtenemos el ID de la venta desde los argumentos
                val idVenta = backStackEntry.arguments?.getInt("idVenta") ?: 0

                // Obtenemos la sesión actual
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // Mostramos la pantalla de detalle
                DetalleVentaScreen(
                    navController = navController,
                    idVenta = idVenta,
                    idDueno = sesionActual.idDueno
                )
            }
        }

        // ==================== GRAFO 4: INVENTARIO Y CATEGORÍAS ====================

        /**
         * Grafo de inventario que contiene las pantallas de gestión de productos y categorías.
         */
        navigation(
            route = Pantallas.GrafoInventario.Raiz.ruta,
            startDestination = Pantallas.GrafoInventario.ListarProductos.ruta
        ) {
            // --- Pantallas de Productos ---

            composable(Pantallas.GrafoInventario.ListarProductos.ruta) {
                // Obtenemos la sesión actual del MainViewModel
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // Llamamos a la pantalla pasando el idDueno y los callbacks de navegación
                ListarProductosScreen(
                    idDueno = sesionActual.idDueno,
                    onNavigateToCrear = {
                        navController.navigate(Pantallas.GrafoInventario.CrearProducto.ruta)
                    },
                    onNavigateToEditar = { producto ->
                        navController.navigate(
                            Pantallas.GrafoInventario.ModificarProducto.crearRuta(producto.idProducto)
                        )
                    }
                )
            }

            composable(Pantallas.GrafoInventario.CrearProducto.ruta) {
                // Obtenemos la sesión actual
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // Llamamos a la nueva pantalla de crear producto
                CrearProductoScreen(
                    navController = navController,
                    idDueno = sesionActual.idDueno
                )
            }

            composable(route = "${Pantallas.GrafoInventario.ModificarProducto.ruta}/{idProducto}",
                arguments = listOf(
                    navArgument("idProducto") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { backStackEntry ->
                // Obtenemos el ID del producto desde los argumentos
                val idProducto = backStackEntry.arguments?.getInt("idProducto") ?: 0

                // Obtenemos la sesión actual
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // Llamamos a la pantalla de modificar producto
                ModificarProductoScreen(
                    navController = navController,
                    idProducto = idProducto,
                    idDueno = sesionActual.idDueno
                )
            }

            // --- Pantallas de Categorías ---

            composable(Pantallas.GrafoInventario.ListarCategoria.ruta) {
                // Obtenemos la sesión actual del MainViewModel
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // 🔥 REFACTORIZACIÓN: Factory centralizada
                val categoriaViewModel: CategoriaViewModel = viewModel(
                    factory = repositoryProvider.categoriaViewModelFactory()
                )

                // Llamamos a la pantalla pasando el idDueno
                ListarCategoriasScreen(
                    navController = navController,
                    viewModel = categoriaViewModel,
                    idDueno = sesionActual.idDueno
                )
            }

            composable(Pantallas.GrafoInventario.CrearCategoria.ruta) {
                // Obtenemos la sesión actual
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // Llamamos a la nueva pantalla de crear categoría
                CrearCategoriaScreen(
                    navController = navController,
                    idDueno = sesionActual.idDueno
                )
            }

            // composable(Pantallas.GrafoInventario.ModificarCategoria.ruta) {}
            composable(
                route = "${Pantallas.GrafoInventario.ModificarCategoria.ruta}/{idCategoria}",
                arguments = listOf(navArgument("idCategoria") {
                        type = NavType.IntType
                        defaultValue = 0
                    })
            ) { backStackEntry ->
                // Obtenemos el ID de la categoría desde los argumentos
                val idCategoria = backStackEntry.arguments?.getInt("idCategoria") ?: 0

                // Obtenemos la sesión actual
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // Llamamos a la nueva pantalla de modificar categoría
                ModificarCategoriaScreen(
                    navController = navController,
                    idCategoria = idCategoria,
                    idDueno = sesionActual.idDueno
                )
            }
        }

        // ==================== GRAFO 5: REPORTES ====================

        /**
         * Grafo de reportes que contiene las pantallas de análisis y reportes.
         */
        navigation(
            route = Pantallas.GrafoReportes.Raiz.ruta,
            startDestination = Pantallas.GrafoReportes.ReporteVentas.ruta
        ) {
            // Pantalla de reporte de ventas
            composable(Pantallas.GrafoReportes.ReporteVentas.ruta) {
                ReporteVentasScreen(navController = navController)
            }

            // Pantalla de reporte de productos
            composable(Pantallas.GrafoReportes.ReporteProductos.ruta) {
                ReporteProductosScreen(navController = navController)
            }
        }

        // ==================== GRAFO 6: AUDITORÍA ====================

        /**
         * Grafo de auditoría que contiene las pantallas de historial de acciones.
         */
        navigation(
            route = Pantallas.GrafoAuditoria.Raiz.ruta,
            startDestination = Pantallas.GrafoAuditoria.HistorialAuditoria.ruta
        ) {
            // Pantalla de historial de auditoría
            composable(Pantallas.GrafoAuditoria.HistorialAuditoria.ruta) {
                // Obtenemos la sesión actual del MainViewModel
                val sesionActual by mainViewModel.sesionActual.collectAsState()

                // Mostramos la pantalla de auditoría
                AuditoriaScreen(
                    navController = navController,
                    idDueno = sesionActual.idDueno
                )
            }
        }
    }
}