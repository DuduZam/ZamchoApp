package com.dutech.kioskoauthmanager.presentation.Venta

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.dutech.kioskoauthmanager.R
import com.dutech.kioskoauthmanager.di.RepositoryProvider
import com.dutech.kioskoauthmanager.domain.model.Producto
import com.dutech.kioskoauthmanager.presentation.Inventario.Producto.ProductoViewModel
import com.dutech.kioskoauthmanager.presentation.Inventario.Producto.EstadoLista as EstadoListaProductos

/**
 * Pantalla para registrar una nueva venta con diseño moderno.
 *
 * Muestra:
 * - Grid de productos disponibles con imágenes
 * - Indicador "AGREGADO" cuando un producto está en el carrito
 * - Carrito flotante en la parte inferior
 * - Selector de forma de pago (Efectivo/QR)
 * - Total de la venta (reactivo a cambios)
 * - Botón para confirmar venta
 *
 * @param navController Controlador de navegación
 * @param idDueno ID del dueño actual
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrarVentaScreen(
    navController: NavController,
    idDueno: Int
) {
    // ==================== SETUP DE VIEWMODELS ====================

    val context = LocalContext.current
    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }

    val ventaViewModel: VentaViewModel = viewModel(
        factory = repositoryProvider.ventaViewModelFactory()
    )

    val productoViewModel: ProductoViewModel = viewModel(
        factory = repositoryProvider.productoViewModelFactory()
    )

    // ==================== ESTADOS ====================

    val estadoOperacion by ventaViewModel.estadoOperacion.collectAsState()
    val carrito by ventaViewModel.carrito.collectAsState()
    val formaPago by ventaViewModel.formaPago.collectAsState()

    val estadoListaProductos by productoViewModel.estadoLista.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    // Total calculado reactivamente desde el carrito
    val total = remember(carrito) {
        carrito.sumOf { (it.precio * it.cantidad).toDouble() }.toFloat()
    }

    // Estado para mostrar/ocultar el carrito expandido
    var mostrarCarritoExpandido by remember { mutableStateOf(false) }

    // ==================== EFECTOS ====================

    LaunchedEffect(Unit) {
        productoViewModel.cargarProductos()
        ventaViewModel.limpiarCarrito()
    }

    LaunchedEffect(estadoOperacion) {
        when (estadoOperacion) {
            is EstadoOperacion.Exitoso -> {
                snackbarHostState.showSnackbar("Venta registrada exitosamente")
                ventaViewModel.resetearEstadoOperacion()
                navController.popBackStack()
            }
            is EstadoOperacion.Error -> {
                val mensaje = (estadoOperacion as EstadoOperacion.Error).mensaje
                snackbarHostState.showSnackbar(mensaje)
                ventaViewModel.resetearEstadoOperacion()
            }
            else -> {}
        }
    }

    // ==================== UI ====================

    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Nueva Venta") },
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
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Grid de productos
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (val estado = estadoListaProductos) {
                        is EstadoListaProductos.Cargando -> {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        is EstadoListaProductos.Exitoso -> {
                            val productosDisponibles = estado.productos.filter {
                                it.estaDisponibleParaVenta()
                            }

                            if (productosDisponibles.isEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.Warning,
                                        null,
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("No hay productos disponibles")
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    contentPadding = PaddingValues(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(productosDisponibles) { producto ->
                                        // Verificamos si el producto está en el carrito
                                        val cantidadEnCarrito = carrito.find {
                                            it.idProducto == producto.idProducto
                                        }?.cantidad ?: 0

                                        ProductoCardGrid(
                                            producto = producto,
                                            cantidadEnCarrito = cantidadEnCarrito,
                                            onAgregar = {
                                                ventaViewModel.agregarProductoAlCarrito(
                                                    idProducto = producto.idProducto,
                                                    nombreProducto = producto.nombre,
                                                    precio = producto.precio
                                                )
                                            },
                                            onDisminuir = {
                                                if (cantidadEnCarrito > 0) {
                                                    ventaViewModel.actualizarCantidadProducto(
                                                        producto.idProducto,
                                                        cantidadEnCarrito - 1
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        is EstadoListaProductos.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("Error al cargar productos")
                                Button(onClick = { productoViewModel.cargarProductos() }) {
                                    Text("Reintentar")
                                }
                            }
                        }
                        else -> {}
                    }
                }

                // Barra inferior con carrito y acciones
                if (carrito.isNotEmpty()) {
                    BarraInferiorVenta(
                        carrito = carrito,
                        total = total,
                        formaPago = formaPago,
                        onCambiarFormaPago = { ventaViewModel.actualizarFormaPago(it) },
                        onConfirmarVenta = { ventaViewModel.registrarVenta(idDueno) },
                        onToggleCarrito = { mostrarCarritoExpandido = !mostrarCarritoExpandido },
                        procesando = estadoOperacion is EstadoOperacion.Procesando,
                        onEliminar = { idProducto ->
                            ventaViewModel.eliminarProductoDelCarrito(idProducto)
                        },
                        mostrarCarritoExpandido = mostrarCarritoExpandido,
                        onLimpiarCarrito = { ventaViewModel.limpiarCarrito() }
                    )
                }
            }
        }
    }
}

/**
 * Card de producto en el grid con diseño moderno.
 *
 * @param producto El producto a mostrar
 * @param cantidadEnCarrito Cantidad actual en el carrito
 * @param onAgregar Callback al agregar al carrito
 * @param onDisminuir Callback al disminuir cantidad
 */
@Composable
fun ProductoCardGrid(
    producto: Producto,
    cantidadEnCarrito: Int,
    onAgregar: () -> Unit,
    onDisminuir: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Imagen del producto
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(producto.obtenerFotoUrlCompleta() ?: R.drawable.default_product)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Foto de ${producto.nombre}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Badge "AGREGADO" si está en el carrito
                    if (cantidadEnCarrito > 0) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "AGREGADO",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Información del producto
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Text(
                        text = producto.nombre,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = "${producto.precioFormateado()} Bs.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Controles de cantidad
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Botón disminuir
                        IconButton(
                            onClick = onDisminuir,
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                Icons.Default.Remove,
                                "Disminuir",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Cantidad
                        Text(
                            text = "$cantidadEnCarrito",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        // Botón agregar
                        IconButton(
                            onClick = onAgregar,
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                Icons.Default.Add,
                                "Agregar",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Barra inferior con carrito y acciones de pago.
 *
 * @param carrito Lista de items en el carrito
 * @param total Total de la venta (reactivo)
 * @param formaPago Forma de pago seleccionada
 * @param onCambiarFormaPago Callback al cambiar forma de pago
 * @param onConfirmarVenta Callback al confirmar venta
 * @param onToggleCarrito Callback al mostrar/ocultar carrito
 * @param procesando Si está procesando la venta
 * @param onEliminar Callback al eliminar item
 * @param mostrarCarritoExpandido Si se muestra el carrito expandido
 * @param onLimpiarCarrito Callback al limpiar todo el carrito
 */
@Composable
fun BarraInferiorVenta(
    carrito: List<ItemCarrito>,
    total: Float,
    formaPago: Boolean,
    onCambiarFormaPago: (Boolean) -> Unit,
    onConfirmarVenta: () -> Unit,
    onToggleCarrito: () -> Unit,
    procesando: Boolean,
    onEliminar: (Int) -> Unit,
    mostrarCarritoExpandido: Boolean,
    onLimpiarCarrito: () -> Unit
) {
    // Estado para el drag vertical
    var offsetY by remember { mutableStateOf(0f) }

    // Umbral para cerrar el carrito (50dp)
    val dismissThreshold = 50f

    Surface(
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            // Carrito expandido con gesto de arrastre
            if (mostrarCarritoExpandido) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    // Si arrastra más del umbral, cerrar
                                    if (offsetY > dismissThreshold) {
                                        onToggleCarrito()
                                    }
                                    offsetY = 0f
                                },
                                onDragCancel = {
                                    offsetY = 0f
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    // Solo permitir arrastrar hacia abajo
                                    if (dragAmount > 0) {
                                        offsetY += dragAmount
                                    }
                                }
                            )
                        }
                        .padding(16.dp)
                ) {
                    // Indicador de arrastre (handle)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pedido Actual (${carrito.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = onLimpiarCarrito) {
                            Text("LIMPIAR TODO", color = MaterialTheme.colorScheme.error)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(carrito) { item ->
                            ItemCarritoFila(
                                item = item,
                                onEliminar = { onEliminar(item.idProducto) }
                            )
                        }
                    }
                }

                Divider()
            }

            // Barra de acciones principal
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Botón toggle carrito + selector forma de pago
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Indicador de carrito
                    Surface(
                        onClick = onToggleCarrito,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "(${carrito.size})",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Selectores de forma de pago
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Botón Efectivo
                        Surface(
                            onClick = { onCambiarFormaPago(false) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (!formaPago) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = if (formaPago) ButtonDefaults.outlinedButtonBorder else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Payments,
                                    null,
                                    tint = if (!formaPago) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Efectivo",
                                    color = if (!formaPago) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Botón QR
                        Surface(
                            onClick = { onCambiarFormaPago(true) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (formaPago) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = if (!formaPago) ButtonDefaults.outlinedButtonBorder else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.QrCode,
                                    null,
                                    tint = if (formaPago) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "QR",
                                    color = if (formaPago) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Total y botón confirmar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TOTAL A PAGAR",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${String.format("%.2f", total)} Bs.",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Button(
                        onClick = onConfirmarVenta,
                        enabled = !procesando,
                        modifier = Modifier.height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (procesando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "Confirmar Venta",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Icon(Icons.Default.ArrowForward, null)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Item del carrito en la lista expandida.
 *
 * @param item Item del carrito
 * @param onEliminar Callback al eliminar
 */
@Composable
fun ItemCarritoFila(
    item: ItemCarrito,
    onEliminar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surface,
                RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.ShoppingCart,
                    null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = item.nombreProducto,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "x${item.cantidad}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${item.subtotalFormateado()} Bs.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onEliminar) {
                Icon(
                    Icons.Default.Delete,
                    "Eliminar",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}