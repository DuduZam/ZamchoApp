package com.dutech.kioskoauthmanager.presentation.Inventario.Categoria

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dutech.kioskoauthmanager.di.RepositoryProvider
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.CrearCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.EliminarCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ListarCategoriasUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ModificarCategoriaUseCase

/**
 * Pantalla para modificar una categoría existente.
 *
 * Muestra:
 * - Campo de texto precargado con el nombre actual
 * - Botón para guardar cambios
 * - Validaciones en tiempo real
 * - Mensajes de error/éxito
 *
 * @param navController Controlador de navegación
 * @param idCategoria ID de la categoría a modificar
 * @param idDueno ID del dueño actual
 * @param nombreActual Nombre actual de la categoría (opcional, se carga desde el servidor si no se pasa)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModificarCategoriaScreen(
    navController: NavController,
    idCategoria: Int,
    idDueno: Int,
    nombreActual: String? = null
) {
    // ==================== SETUP DE VIEWMODEL ====================

    // Obtenemos el contexto y el RepositoryProvider
    val context = LocalContext.current
    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }

    // Creamos los UseCases necesarios
    val listarCategoriasUseCase = remember {
        ListarCategoriasUseCase(
            categoriaRepository = repositoryProvider.categoriaRepository
        )
    }
    val crearCategoriaUseCase = remember {
        CrearCategoriaUseCase(
            categoriaRepository = repositoryProvider.categoriaRepository
        )
    }
    val modificarCategoriaUseCase = remember {
        ModificarCategoriaUseCase(
            categoriaRepository = repositoryProvider.categoriaRepository
        )
    }
    val eliminarCategoriaUseCase = remember {
        EliminarCategoriaUseCase(
            categoriaRepository = repositoryProvider.categoriaRepository
        )
    }

    // Creamos el ViewModel con su factory
    val viewModel: CategoriaViewModel = viewModel(
        factory = CategoriaViewModelFactory(
            listarCategoriasUseCase = listarCategoriasUseCase,
            crearCategoriaUseCase = crearCategoriaUseCase,
            modificarCategoriaUseCase = modificarCategoriaUseCase,
            eliminarCategoriaUseCase = eliminarCategoriaUseCase
        )
    )

    // ==================== ESTADOS ====================

    // Observamos el campo nombre
    val nombre by viewModel.nombre.collectAsState()

    // Observamos el estado de la operación
    val estadoOperacion by viewModel.estadoOperacion.collectAsState()

    // Snackbar para mensajes
    val snackbarHostState = remember { SnackbarHostState() }

    // Estado para mostrar errores de validación
    var errorNombre by remember { mutableStateOf<String?>(null) }

    // Estado para detectar si hay cambios
    var nombreOriginal by remember { mutableStateOf("") }
    val hayCambios = nombre != nombreOriginal && nombre.isNotBlank()

    // ==================== EFECTOS ====================

    // Cargamos el nombre actual al entrar a la pantalla
    LaunchedEffect(Unit) {
        if (nombreActual != null) {
            viewModel.actualizarNombre(nombreActual)
            nombreOriginal = nombreActual
        } else {
            // Si no se pasó el nombre, cargamos la lista y buscamos la categoría
            viewModel.cargarCategorias()
        }
    }

    // Si se cargó la lista, buscamos la categoría por ID
    LaunchedEffect(viewModel.estadoLista.collectAsState().value) {
        val estadoLista = viewModel.estadoLista.value
        if (estadoLista is EstadoLista.Exitoso && nombreOriginal.isEmpty()) {
            val categoria = estadoLista.categorias.find { it.idCategoria == idCategoria }
            if (categoria != null) {
                viewModel.actualizarNombre(categoria.nombre)
                nombreOriginal = categoria.nombre
            }
        }
    }

    // Manejamos el resultado de la operación
    LaunchedEffect(estadoOperacion) {
        when (estadoOperacion) {
            is EstadoOperacion.Exitoso -> {
                snackbarHostState.showSnackbar(
                    message = "Categoría modificada exitosamente",
                    duration = SnackbarDuration.Short
                )
                viewModel.resetearEstadoOperacion()
                // Navegamos de regreso
                navController.popBackStack()
            }
            is EstadoOperacion.Error -> {
                val mensaje = (estadoOperacion as EstadoOperacion.Error).mensaje
                snackbarHostState.showSnackbar(
                    message = mensaje,
                    duration = SnackbarDuration.Long
                )
                viewModel.resetearEstadoOperacion()
            }
            else -> {}
        }
    }

    // Validación del nombre en tiempo real
    LaunchedEffect(nombre) {
        errorNombre = when {
            nombre.isBlank() -> "El nombre no puede estar vacío"
            nombre.length < 2 -> "El nombre debe tener al menos 2 caracteres"
            nombre.length > 50 -> "El nombre no puede tener más de 50 caracteres"
            else -> null
        }
    }

    // ==================== UI ====================

    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Modificar Categoría") },
//                navigationIcon = {
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(
//                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
//                            contentDescription = "Volver"
//                        )
//                    }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(
//                    containerColor = MaterialTheme.colorScheme.primaryContainer,
//                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
//                )
//            )
//        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
//        floatingActionButton = {
//            // Botón flotante para guardar (solo si hay cambios)
//            if (hayCambios && errorNombre == null) {
//                FloatingActionButton(
//                    onClick = {
//                        viewModel.modificarCategoria(
//                            idCategoria = idCategoria,
//                            idDueno = idDueno
//                        )
//                    },
//                    containerColor = MaterialTheme.colorScheme.primary
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.Check,
//                        contentDescription = "Guardar cambios"
//                    )
//                }
//            }
//        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Mostrar loading overlay si está procesando
            if (estadoOperacion is EstadoOperacion.Procesando) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Guardando cambios...")
                    }
                }
            } else {
                // Formulario
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Título de la sección
                    Text(
                        text = "Editar Categoría",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    // Descripción
                    Text(
                        text = "Modifica el nombre de la categoría. Los productos asociados mantendrán esta categoría automáticamente.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Campo de texto para el nombre
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { viewModel.actualizarNombre(it) },
                        label = { Text("Nombre de la categoría") },
                        placeholder = { Text("Ej: Bebidas, Snacks, Golosinas") },
                        isError = errorNombre != null,
                        supportingText = {
                            if (errorNombre != null) {
                                Text(
                                    text = errorNombre!!,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Text("${nombre.length}/50 caracteres")
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Indicador de cambios
                    if (hayCambios) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary
                                )
                                Column {
                                    Text(
                                        text = "Hay cambios sin guardar",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Presiona el botón ✓ para guardar",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    // Card informativa
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ℹ️ Información:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• Los productos mantienen su categoría actual",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• El cambio se refleja inmediatamente",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• No afecta el historial de ventas",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Botón de guardar (alternativo al FAB)
                    Button(
                        onClick = {
                            viewModel.modificarCategoria(
                                idCategoria = idCategoria,
                                idDueno = idDueno
                            )
                        },
                        enabled = hayCambios && errorNombre == null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Guardar Cambios")
                    }
                }
            }
        }
    }
}