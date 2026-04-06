package com.dutech.kioskoauthmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.dutech.kioskoauthmanager.di.RepositoryProvider
import com.dutech.kioskoauthmanager.domain.model.DuenoSession
import com.dutech.kioskoauthmanager.domain.usecase.autenticacion.LoginUseCase
import com.dutech.kioskoauthmanager.domain.usecase.autenticacion.LogoutUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Dueno.ObservarSesionUseCase
import com.dutech.kioskoauthmanager.presentation.autenticacion.LoginViewModel
import com.dutech.kioskoauthmanager.presentation.autenticacion.LoginViewModelFactory
import com.dutech.kioskoauthmanager.presentation.main.MainViewModel
import com.dutech.kioskoauthmanager.presentation.main.MainViewModelFactory
import com.dutech.kioskoauthmanager.ui.components.AppNavigationDrawer
import com.dutech.kioskoauthmanager.ui.navigation.NavegacionPOS
import com.dutech.kioskoauthmanager.ui.navigation.Pantallas
import com.dutech.kioskoauthmanager.ui.theme.KioskoAuthManagerTheme
// Imagenes del sistema
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.dutech.kioskoauthmanager.R

import okhttp3.OkHttpClient
import kotlinx.coroutines.launch

/**
 * Activity principal de la aplicación KioskoAuth POS.
 *
 * Clean Architecture ✅:
 * - MainActivity NO contiene lógica de negocio
 * - Solo orquesta ViewModels y la navegación
 * - Todas las dependencias se inyectan mediante RepositoryProvider
 *
 * SOLID Principles ✅:
 * - Single Responsibility: Solo maneja la inicialización de la UI
 * - Dependency Inversion: Depende de abstracciones (UseCases) no de implementaciones
 * - Open/Closed: Extensible mediante nuevos grafos de navegación sin modificar esta clase
 *
 * Responsabilidades:
 * 1. Inicializar el RepositoryProvider (DI manual)
 * 2. Crear los ViewModels con sus dependencias
 * 3. Manejar la navegación con grafos anidados
 * 4. Mostrar el NavigationDrawer cuando hay sesión activa
 * 5. Redirigir automáticamente al Login cuando se cierra sesión
 */
class MainActivity : ComponentActivity() {

    /**
     * Provider de repositorios (singleton manual de DI).
     *
     * SOLID - Dependency Inversion Principle:
     * Usamos un Service Locator pattern simple en lugar de depender
     * directamente de implementaciones concretas.
     */
    private lateinit var repositoryProvider: RepositoryProvider

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Habilita el edge-to-edge (contenido debajo de las barras del sistema)
        enableEdgeToEdge()

        // Inicializamos el RepositoryProvider con el contexto
        // Esto solo se ejecuta UNA VEZ durante el ciclo de vida de la app
        repositoryProvider = RepositoryProvider.getInstance(this)

        // Configuramos el contenido de Compose
        setContent {
            // Aplicamos el tema personalizado de Material 3
            KioskoAuthManagerTheme {
                // Surface es el contenedor base de Material Design
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Composable principal de la app
                    KioskoAuthApp(repositoryProvider = repositoryProvider)
                }
            }
        }
    }
}

/**
 * Composable principal que orquesta toda la aplicación.
 *
 * Clean Architecture ✅:
 * - Capa de Presentación (UI Layer)
 * - Se comunica con el Dominio a través de ViewModels
 * - No conoce detalles de implementación de Data
 *
 * Responsabilidades:
 * - Observar la sesión actual de forma reactiva
 * - Decidir si mostrar Login o POS según la sesión
 * - Mostrar NavigationDrawer cuando hay sesión activa
 * - Redirigir automáticamente al Login cuando se cierra sesión
 *
 * @param repositoryProvider Provider que contiene todos los repositories
 */
@Composable
fun KioskoAuthApp(repositoryProvider: RepositoryProvider) {

    // ==================== CREACIÓN DE USE CASES ====================

    /**
     * UseCases creados con remember {} para evitar recrearlos
     * en cada recomposición.
     *
     * SOLID - Single Responsibility:
     * Cada UseCase tiene UNA sola responsabilidad bien definida.
     */

    val observarSesionUseCase = remember {
        ObservarSesionUseCase(
            sessionRepository = repositoryProvider.sessionRepository
        )
    }

    val logoutUseCase = remember {
        LogoutUseCase(
            sessionRepository = repositoryProvider.sessionRepository
        )
    }

    val loginUseCase = remember {
        LoginUseCase(
            autenticacionRepository = repositoryProvider.autenticacionRepository,
            sessionRepository = repositoryProvider.sessionRepository
        )
    }

    // ==================== CREACIÓN DE VIEWMODELS ====================

    /**
     * ViewModels creados mediante viewModel() de Compose.
     * Se mantienen durante cambios de configuración (rotación, etc.)
     *
     * MVVM Pattern ✅:
     * - ViewModels exponen estados observables
     * - La UI reacciona automáticamente a cambios
     */

    val mainViewModel: MainViewModel = viewModel(
        factory = MainViewModelFactory(observarSesionUseCase, logoutUseCase)
    )

    val loginViewModel: LoginViewModel = viewModel(
        factory = LoginViewModelFactory(loginUseCase)
    )

    // ==================== OBSERVACIÓN DE LA SESIÓN ====================

    /**
     * Colectamos la sesión actual de forma reactiva.
     *
     * Reactividad ✅:
     * Cada vez que cambie la sesión (login, logout, actualizar perfil),
     * este composable se recompondrá automáticamente.
     */

    val sesionActual by mainViewModel.sesionActual.collectAsState()
    val sesionValida = DuenoSession.esSessionValida(sesionActual)

    // ==================== NAVEGACIÓN ====================

    /**
     * NavController creado con rememberNavController().
     * Se mantiene durante recomposiciones pero se reinicia si el composable se elimina.
     *
     * 🔥 FIX CRÍTICO: Ahora el NavController está FUERA del if/else
     * para que no se elimine cuando cambia sesionValida.
     */
    val navController = rememberNavController()

    // ==================== EFECTO PARA REDIRIGIR AL LOGIN ====================

    /**
     * LaunchedEffect que observa cambios en sesionValida.
     *
     * Side Effect Management ✅:
     * Cuando sesionValida cambia de true a false (logout),
     * navega automáticamente al Login y limpia el back stack.
     *
     * 🔥 FIX CRÍTICO DEL BUG DE LOGOUT:
     * - Usamos popUpTo(navController.graph.id) para limpiar TODA la pila
     * - Añadimos inclusive = true para eliminar también el destino raíz
     * - launchSingleTop previene múltiples instancias del Login
     */
    LaunchedEffect(sesionValida) {
        if (!sesionValida) {
            // Si no hay sesión válida, navegamos al Login
            navController.navigate(Pantallas.GrafoAutenticacion.IniciarSesion.ruta) {
                // Limpiamos TOD0 el back stack hasta el grafo raíz
                popUpTo(navController.graph.id) { inclusive = true }
                // Evitamos múltiples instancias del Login
                launchSingleTop = true
            }
        }
    }

    // ==================== UI PRINCIPAL ====================

    if (sesionValida) {
        // ========== HAY SESIÓN ACTIVA: MOSTRAR POS CON DRAWER ==========
        POSConDrawer(
            navController = navController,
            loginViewModel = loginViewModel,
            mainViewModel = mainViewModel,
            repositoryProvider = repositoryProvider,
            sesionActual = sesionActual
        )

    } else {
        // ========== NO HAY SESIÓN: MOSTRAR SOLO NAVEGACIÓN (LOGIN) ==========

        /**
         * No mostramos Scaffold ni Drawer en el Login.
         * Esto mejora el rendimiento al iniciar sin sesión.
         */
        NavegacionPOS(
            navController = navController,
            loginViewModel = loginViewModel,
            mainViewModel = mainViewModel,
            repositoryProvider = repositoryProvider,
            sesionActiva = false
        )
    }
}

/**
 * Composable que muestra el POS completo con NavigationDrawer.
 *
 * Clean Architecture ✅:
 * - Separa la UI del Login de la UI del POS
 * - Cada una tiene sus propias responsabilidades
 *
 * Solo se muestra cuando hay una sesión activa.
 * Incluye:
 * - NavigationDrawer con header de cuenta
 * - Scaffold con TopAppBar
 * - NavHost con todas las pantallas del POS
 *
 * @param navController Controlador de navegación
 * @param loginViewModel ViewModel de login
 * @param mainViewModel ViewModel principal
 * @param repositoryProvider Provider de dependencias (NUEVO PARÁMETRO)
 * @param sesionActual Sesión actual del usuario
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun POSConDrawer(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    mainViewModel: MainViewModel,
    repositoryProvider: RepositoryProvider,
    sesionActual: DuenoSession
) {

    /**
     * Estados del drawer y coroutine scope.
     *
     * remember {} previene recrear estos objetos en cada recomposición.
     */
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // ==================== MODAL NAVIGATION DRAWER ====================
    /**
     * ModalNavigationDrawer se carga solo cuando hay sesión válida.
     * Esto mejora el rendimiento inicial.
     */
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                AppNavigationDrawer(
                    navController = navController,
                    sesionActual = sesionActual,
                    alCerrarSesion = {
                        // ✅ El diálogo de confirmación ahora está DENTRO del Drawer
                        // Se maneja automáticamente en AppNavigationDrawer.kt
                        scope.launch {
                            drawerState.close()
                        }
                        // Ejecutamos el logout
                        mainViewModel.cerrarSesion()
                    },
                    alCerrarDrawer = {
                        scope.launch {
                            drawerState.close()
                        }
                    }
                )
            }
        }
    ) {
        // ==================== SCAFFOLD CON TOPBAR ====================
        Scaffold(
            topBar = {
                // TopAppBar
                CenterAlignedTopAppBar(
                    title = {
                        // Reemplazamos el Text por un Image
                        Image(
                            painter = painterResource(id = R.drawable.top_app_bar),
                            contentDescription = "Logo Zamcho POS",
                            // modifier = Modifier.height(40.dp), // Restringimos la altura para que encaje bien
                            contentScale = ContentScale.Fit // Mantiene la proporción original 1002x228
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                if (drawerState.isClosed) {
                                    drawerState.open()
                                } else {
                                    drawerState.close()
                                }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Abrir menú"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        // containerColor usa Primary (Tu color Violeta: 0xFFAD89B5)
                        containerColor = MaterialTheme.colorScheme.primary,
                        // Los contenidos usan OnPrimary (Blanco en modo claro, oscuro en modo oscuro)
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        ) { paddingValues ->
            // ==================== NAV HOST ====================
            /**
             * 🔥 NUEVO: Pasamos repositoryProvider para centralizar DI
             */
            NavegacionPOS(
                navController = navController,
                loginViewModel = loginViewModel,
                mainViewModel = mainViewModel,
                repositoryProvider = repositoryProvider,
                sesionActiva = true,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}