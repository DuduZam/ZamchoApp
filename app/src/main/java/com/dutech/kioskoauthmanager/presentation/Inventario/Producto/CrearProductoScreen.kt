package com.dutech.kioskoauthmanager.presentation.Inventario.Producto

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import com.dutech.kioskoauthmanager.R
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.dutech.kioskoauthmanager.di.RepositoryProvider
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ListarCategoriasUseCase
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.CategoriaViewModel
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.CategoriaViewModelFactory
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.EstadoLista as EstadoListaCategorias
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.CrearCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.EliminarCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ModificarCategoriaUseCase


/**
 * Pantalla para crear un nuevo producto.
 *
 * Muestra:
 * - Campos del formulario (nombre, precio, categoría, foto)
 * - Preview de la imagen si se ingresa URL
 * - Validaciones en tiempo real
 * - Botón para guardar
 *
 * @param navController Controlador de navegación
 * @param idDueno ID del dueño actual
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearProductoScreen(
    navController: NavController,
    idDueno: Int
) {
    // ==================== SETUP DE VIEWMODELS ====================

    val context = LocalContext.current
    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }

    // ViewModel de Producto
    val productoViewModel: ProductoViewModel = viewModel(
        factory = repositoryProvider.productoViewModelFactory()
    )

    // ViewModel de Categoría (para cargar la lista de categorías)
    val categoriaViewModel: CategoriaViewModel = viewModel(
        factory = CategoriaViewModelFactory(
            listarCategoriasUseCase = ListarCategoriasUseCase(repositoryProvider.categoriaRepository),
            crearCategoriaUseCase = CrearCategoriaUseCase(repositoryProvider.categoriaRepository),
            modificarCategoriaUseCase = ModificarCategoriaUseCase(repositoryProvider.categoriaRepository),
            eliminarCategoriaUseCase = EliminarCategoriaUseCase(repositoryProvider.categoriaRepository)
        )
    )

    // ==================== ESTADOS ====================

    val nombre by productoViewModel.nombre.collectAsState()
    val precio by productoViewModel.precio.collectAsState()
    val idCategoriaSeleccionada by productoViewModel.idCategoriaSeleccionada.collectAsState()

    val estadoOperacion by productoViewModel.estadoOperacion.collectAsState()
    val estadoListaCategorias by categoriaViewModel.estadoLista.collectAsState()

    // Solo habilitado si no estamos guardando
    val habilitado =  estadoOperacion != EstadoOperacion.Procesando
    // Recogemos del ViewModel la foto que el usuario haya seleccionado
    val fotoUriSeleccionada by productoViewModel.fotoUriSeleccionada.collectAsState()
    // Este launcher abre la galería y, cuando el usuario elige una foto,
    // se la envía directamente al ViewModel
    val selectorDeImagen = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        // uri será la foto elegida, o null si el usuario canceló
        productoViewModel.seleccionarFoto(uri)
    }

    val snackbarHostState = remember { SnackbarHostState() }

    // Estados de validación
    var errorNombre by remember { mutableStateOf<String?>(null) }
    var errorPrecio by remember { mutableStateOf<String?>(null) }
    var errorCategoria by remember { mutableStateOf<String?>(null) }

    // Estado del dropdown de categorías
    var expandedDropdown by remember { mutableStateOf(false) }

    // Lista de categorías disponibles
    val categorias = when (val estado = estadoListaCategorias) {
        is EstadoListaCategorias.Exitoso -> estado.categorias
        else -> emptyList()
    }

    // ==================== EFECTOS ====================

    LaunchedEffect(Unit) {
        productoViewModel.limpiarCampos()
        categoriaViewModel.cargarCategorias()
    }

    LaunchedEffect(estadoOperacion) {
        when (estadoOperacion) {
            is EstadoOperacion.Exitoso -> {
                snackbarHostState.showSnackbar("Producto creado exitosamente")
                productoViewModel.resetearEstadoOperacion()
                navController.popBackStack()
            }
            is EstadoOperacion.Error -> {
                val mensaje = (estadoOperacion as EstadoOperacion.Error).mensaje
                snackbarHostState.showSnackbar(mensaje)
                productoViewModel.resetearEstadoOperacion()
            }
            else -> {}
        }
    }

    // Validaciones en tiempo real
    LaunchedEffect(nombre) {
        errorNombre = when {
            nombre.isBlank() -> null
            nombre.length < 2 -> "El nombre debe tener al menos 2 caracteres"
            nombre.length > 100 -> "El nombre no puede tener más de 100 caracteres"
            else -> null
        }
    }

    LaunchedEffect(precio) {
        errorPrecio = when {
            precio.isBlank() -> null
            precio.toFloatOrNull() == null -> "Ingresa un precio válido"
            precio.toFloat() <= 0 -> "El precio debe ser mayor a 0"
            precio.toFloat() < 0.5f -> "El precio mínimo es 0.50 Bs."
            precio.toFloat() > 1000f -> "El precio máximo es 1000 Bs."
            else -> null
        }
    }

    LaunchedEffect(idCategoriaSeleccionada) {
        errorCategoria = if (idCategoriaSeleccionada == null) {
            "Debes seleccionar una categoría"
        } else {
            null
        }
    }

    // Validación general del formulario
    val formularioValido = nombre.isNotBlank() &&
            precio.isNotBlank() &&
            idCategoriaSeleccionada != null &&
            errorNombre == null &&
            errorPrecio == null &&
            errorCategoria == null

    // ==================== UI ====================

    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Crear Producto") },
//                navigationIcon = {
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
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
//            if (formularioValido) {
//                FloatingActionButton(
//                    onClick = { productoViewModel.crearProducto(context = context, idDueno = idDueno) }
//                ) {
//                    Icon(Icons.Default.Check, "Guardar")
//                }
//            }
//        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (estadoOperacion is EstadoOperacion.Procesando) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Creando producto...")
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Título
                    Text(
                        text = "Nuevo Producto",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    // ==================== SELECCIONAR FOTO DEL PRODUCTO ====================
                    Box(
                        modifier = Modifier
                            .size(232.dp) // tamaño del contenedor
                            .align(Alignment.CenterHorizontally)
                            .padding(vertical = 16.dp)
                            .clickable(enabled = habilitado) {
                                // Al tocar la foto o el botón → abre la galería
                                selectorDeImagen.launch("image/*")
                            } // click en toda la imagen abre galería
                    ) {
                        AsyncImage(
                            // Prioridad: 1) foto nueva elegida → 2) usa tu imagen default_product
                            model = fotoUriSeleccionada ?: R.drawable.default_product,
                            contentDescription = "Foto de Producto",
                            modifier = Modifier
                                .size(200.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color.Gray, CircleShape), // opcional: borde alrededor
                            contentScale = ContentScale.Crop
                        )

                        // Botón flotante de lápiz para cambiar foto
                        if (habilitado) {
                            IconButton(
                                onClick = { selectorDeImagen.launch("image/*") },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = (-40).dp, y = (-20).dp) //(-20).dp, y = (-20).dp)
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Cambiar foto de Producto",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    // Campo: Nombre
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { productoViewModel.actualizarNombre(it) },
                        label = { Text("Nombre del producto *") },
                        placeholder = { Text("Ej: Coca Cola 500ml") },
                        isError = errorNombre != null,
                        supportingText = {
                            if (errorNombre != null) {
                                Text(errorNombre!!, color = MaterialTheme.colorScheme.error)
                            } else {
                                Text("${nombre.length}/100 caracteres")
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Campo: Precio
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { productoViewModel.actualizarPrecio(it) },
                        label = { Text("Precio (Bs.) *") },
                        placeholder = { Text("Ej: 5.00") },
                        isError = errorPrecio != null,
                        supportingText = {
                            if (errorPrecio != null) {
                                Text(errorPrecio!!, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Dropdown: Categoría
                    ExposedDropdownMenuBox(
                        expanded = expandedDropdown,
                        onExpandedChange = { expandedDropdown = it }
                    ) {
                        OutlinedTextField(
                            value = categorias.find { it.idCategoria == idCategoriaSeleccionada }?.nombre ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoría *") },
                            placeholder = { Text("Selecciona una categoría") },
                            isError = errorCategoria != null,
                            supportingText = {
                                if (errorCategoria != null) {
                                    Text(errorCategoria!!, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false }
                        ) {
                            if (categorias.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("No hay categorías disponibles") },
                                    onClick = {}
                                )
                            } else {
                                categorias.forEach { categoria ->
                                    DropdownMenuItem(
                                        text = { Text(categoria.nombre) },
                                        onClick = {
                                            productoViewModel.actualizarCategoriaSeleccionada(categoria.idCategoria)
                                            expandedDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Botón de guardar
                    Button(
                        onClick = { productoViewModel.crearProducto(context = context, idDueno = idDueno) },
                        enabled = formularioValido,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Check, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Crear Producto")
                    }
                }
            }
        }
    }
}