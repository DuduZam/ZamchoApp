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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingCart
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
import com.dutech.kioskoauthmanager.R
import com.dutech.kioskoauthmanager.di.RepositoryProvider
import com.dutech.kioskoauthmanager.domain.model.Producto
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ListarCategoriasUseCase
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.CategoriaViewModel
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.CategoriaViewModelFactory
import com.dutech.kioskoauthmanager.presentation.Inventario.Categoria.EstadoLista as EstadoListaCategorias
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.CrearCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.EliminarCategoriaUseCase
import com.dutech.kioskoauthmanager.domain.usecase.Inventario.Categoria.ModificarCategoriaUseCase

/**
 * Pantalla para modificar un producto existente.
 *
 * Muestra:
 * - Campos precargados con los datos actuales
 * - Selector de categoría
 * - Preview de imagen
 * - Validaciones en tiempo real
 * - Indicador de cambios sin guardar
 *
 * @param navController Controlador de navegación
 * @param idProducto ID del producto a modificar
 * @param idDueno ID del dueño actual
 * @param producto Producto completo (opcional, se carga si no se pasa)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModificarProductoScreen(
    navController: NavController,
    idProducto: Int,
    idDueno: Int,
    producto: Producto? = null
) {
    // ==================== SETUP DE VIEWMODELS ====================

    val context = LocalContext.current
    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }

    val productoViewModel: ProductoViewModel = viewModel(
        factory = repositoryProvider.productoViewModelFactory()
    )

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
    val fotoUrl by productoViewModel.fotoUrl.collectAsState()
    val idCategoriaSeleccionada by productoViewModel.idCategoriaSeleccionada.collectAsState()

    val estadoOperacion by productoViewModel.estadoOperacion.collectAsState()
    val estadoLista by productoViewModel.estadoLista.collectAsState()
    val estadoListaCategorias by categoriaViewModel.estadoLista.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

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

    var errorNombre by remember { mutableStateOf<String?>(null) }
    var errorPrecio by remember { mutableStateOf<String?>(null) }
    var errorCategoria by remember { mutableStateOf<String?>(null) }
    var expandedDropdown by remember { mutableStateOf(false) }

    // Estados originales para detectar cambios
    var nombreOriginal by remember { mutableStateOf("") }
    var precioOriginal by remember { mutableStateOf("") }
    var categoriaOriginal by remember { mutableStateOf<Int?>(null) }

    val hayCambios = nombre != nombreOriginal ||
            precio != precioOriginal ||
            idCategoriaSeleccionada != categoriaOriginal ||
            fotoUriSeleccionada != null

    val categorias = when (val estado = estadoListaCategorias) {
        is EstadoListaCategorias.Exitoso -> estado.categorias
        else -> emptyList()
    }

    // ==================== EFECTOS ====================

    LaunchedEffect(Unit) {
        categoriaViewModel.cargarCategorias()

        if (producto != null) {
            productoViewModel.cargarProductoParaEditar(producto)
//            nombreOriginal = producto.nombre
//            precioOriginal = producto.precio.toString()
//            categoriaOriginal = producto.idCategoria
        } else {
            productoViewModel.cargarProductos()
        }
    }

    LaunchedEffect(estadoLista) {
        if (producto == null && estadoLista is EstadoLista.Exitoso) {
            val productoEncontrado = (estadoLista as EstadoLista.Exitoso)
                .productos
                .find { it.idProducto == idProducto }

            if (productoEncontrado != null) {
                productoViewModel.cargarProductoParaEditar(productoEncontrado)
//                nombreOriginal = productoEncontrado.nombre
//                precioOriginal = productoEncontrado.precio.toString()
//                categoriaOriginal = productoEncontrado.idCategoria
            }
        }
    }

    LaunchedEffect(estadoOperacion) {
        when (estadoOperacion) {
            is EstadoOperacion.Exitoso -> {
                snackbarHostState.showSnackbar("Producto modificado exitosamente")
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

    LaunchedEffect(nombre) {
        errorNombre = when {
            nombre.isBlank() -> "El nombre no puede estar vacío"
            nombre.length < 2 -> "El nombre debe tener al menos 2 caracteres"
            nombre.length > 100 -> "El nombre no puede tener más de 100 caracteres"
            else -> null
        }
    }

    LaunchedEffect(precio) {
        errorPrecio = when {
            precio.isBlank() -> "El precio no puede estar vacío"
            precio.toFloatOrNull() == null -> "Ingresa un precio válido"
            precio.toFloat() <= 0 -> "El precio debe ser mayor a 0"
            precio.toFloat() < 0.5f -> "El precio mínimo es Bs. 0.50"
            precio.toFloat() > 1000f -> "El precio máximo es Bs. 1000"
            else -> null
        }
    }

    val formularioValido = hayCambios &&
            errorNombre == null &&
            errorPrecio == null &&
            errorCategoria == null

    // Función para obtener la URL reactiva del ViewModel
    fun obtenerUrlReactiva(): String? {
        return if (fotoUrl.isNotBlank()) {
            // Asumo que tu base es http:// al igual que en Perfil.
            // Si obtenerFotoUrlCompleta() hacía algo más, pon esa lógica aquí.
            if (fotoUrl.startsWith("http")) fotoUrl else "http://$fotoUrl"
        } else {
            null
        }
    }

    // ==================== UI ====================
    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Modificar Producto") },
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
//                    onClick = {
//                        productoViewModel.actualizarProducto(context = context, idProducto = idProducto, idDueno = idDueno)
//                    }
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
                        Text("Guardando cambios...")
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
                    Text(
                        text = "Editar Producto",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    // Primero, asegúrate de tener una referencia al producto actual para acceder a sus métodos
                    // Podrías obtenerlo del estado del ViewModel o del parámetro de la función
                    val productoActual = if (producto != null) {
                        producto
                    } else {
                        (estadoLista as? EstadoLista.Exitoso)?.productos?.find { it.idProducto == idProducto }
                    }

                    // ==================== SELECCIONAR FOTO DEL PRODUCTO ====================
                    Box(
                        modifier = Modifier
                            .size(200.dp) // tamaño del contenedor
                            .align(Alignment.CenterHorizontally)
                    ) {
                        AsyncImage(
                            // Prioridad: 1) foto nueva elegida → 2) foto del producto → 3) usa tu imagen default_product
                            model = fotoUriSeleccionada ?: obtenerUrlReactiva() ?: R.drawable.default_product,
                            contentDescription = "Foto de Producto",
                            modifier = Modifier
                                .fillMaxSize()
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
                                    // Offset calculado matemáticamente para que el centro del botón quede sobre el borde del círculo
                                    .offset(x = (-8).dp, y = (-8).dp)
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Cambiar foto de Producto",
                                    tint = Color.White
                                )
                            }

                            // --- BOTÓN 2: ELIMINAR (Condicional) ---
                            // Solo aparece si hay una URI seleccionada actualmente O si la URL del servidor no está vacía
                            if (fotoUriSeleccionada != null || fotoUrl.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        productoViewModel.limpiarFoto()      // Borra la selección temporal
                                        productoViewModel.actualizarFotoUrl("") // Borra la referencia del servidor en la UI
                                    },
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        // Offset simétrico exacto, con X en positivo para empujarlo a la derecha y Y en negativo hacia arriba
                                        .offset(x = 8.dp, y = (-8).dp)
                                        .size(40.dp)
                                        .background(MaterialTheme.colorScheme.error, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Eliminar",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { productoViewModel.actualizarNombre(it) },
                        label = { Text("Nombre del producto *") },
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

                    OutlinedTextField(
                        value = precio,
                        onValueChange = { productoViewModel.actualizarPrecio(it) },
                        label = { Text("Precio (Bs.) *") },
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

                    ExposedDropdownMenuBox(
                        expanded = expandedDropdown,
                        onExpandedChange = { expandedDropdown = it }
                    ) {
                        OutlinedTextField(
                            value = categorias.find { it.idCategoria == idCategoriaSeleccionada }?.nombre ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoría *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false }
                        ) {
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

//                    OutlinedTextField(
//                        value = fotoUrl,
//                        onValueChange = { productoViewModel.actualizarFotoUrl(it) },
//                        label = { Text("URL de la foto (opcional)") },
//                        placeholder = { Text("https://ejemplo.com/foto.jpg") },
//                        singleLine = true,
//                        modifier = Modifier.fillMaxWidth()
//                    )
//
//                    if (fotoUrl.isNotBlank()) {
//                        Card(modifier = Modifier.fillMaxWidth()) {
//                            Column(
//                                modifier = Modifier.padding(16.dp),
//                                horizontalAlignment = Alignment.CenterHorizontally,
//                                verticalArrangement = Arrangement.spacedBy(8.dp)
//                            ) {
//                                Text("Vista previa:", style = MaterialTheme.typography.labelMedium)
//                                AsyncImage(
//                                    model = fotoUrl,
//                                    contentDescription = "Preview",
//                                    modifier = Modifier.size(120.dp)
//                                )
//                            }
//                        }
//                    }

                    if (hayCambios) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.tertiary)
                                Column {
                                    Text("Hay cambios sin guardar",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold)
                                    Text("Presiona el botón ✓ para guardar",
                                        style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { productoViewModel.actualizarProducto(context = context, idProducto = idProducto, idDueno = idDueno) },
                        enabled = formularioValido,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Check, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Guardar Cambios")
                    }
                }
            }
        }
    }
}