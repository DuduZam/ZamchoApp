//package com.dutech.kioskoauthmanager.presentation.Venta
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.ArrowBack
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import androidx.navigation.NavController
//import com.dutech.kioskoauthmanager.di.RepositoryProvider
//import com.dutech.kioskoauthmanager.domain.model.DetalleVenta
//import com.dutech.kioskoauthmanager.domain.model.EstadoVenta
//import com.dutech.kioskoauthmanager.domain.model.Venta
//
///**
// * Pantalla de detalles de una venta específica.
// *
// * Muestra:
// * - Información completa de la venta (fecha, hora, estado, forma de pago, total)
// * - Lista de productos vendidos con cantidades y subtotales
// * - Total general de la venta
// * - Opción para cambiar estado de la venta
// *
// * @param navController Controlador de navegación
// * @param idVenta ID de la venta a mostrar (recibido como argumento de navegación)
// * @param idDueno ID del dueño actual (para auditoría al cambiar estado)
// */
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun DetalleVentaScreen(
//    navController: NavController,
//    idVenta: Int,
//    idDueno: Int
//) {
//    // ==================== SETUP DE VIEWMODEL ====================
//
//    // Obtenemos el contexto y el RepositoryProvider
//    val context = LocalContext.current
//    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }
//
//    // Creamos el ViewModel con su factory
//    val viewModel: VentaViewModel = viewModel(
//        factory = repositoryProvider.ventaViewModelFactory()
//    )
//
//    // ==================== ESTADOS ====================
//
//    // Estados del ViewModel
//    val estadoDetalles by viewModel.estadoDetalles.collectAsState()
//    val estadoOperacion by viewModel.estadoOperacion.collectAsState()
//
//    // Estados locales para la UI
//    val snackbarHostState = remember { SnackbarHostState() }
//    var ventaActual by remember { mutableStateOf<Venta?>(null) }
//    var mostrarDialogoCambioEstado by remember { mutableStateOf(false) }
//
//    // ==================== EFECTOS ====================
//
//    // Cargamos los detalles de la venta al iniciar la pantalla
//    LaunchedEffect(idVenta) {
//        viewModel.cargarDetallesVenta(idVenta)
//    }
//
//    // Manejamos los cambios en el estado de operación (al cambiar estado de venta)
//    LaunchedEffect(estadoOperacion) {
//        when (estadoOperacion) {
//            is EstadoOperacion.Exitoso -> {
//                snackbarHostState.showSnackbar("Estado actualizado exitosamente")
//                viewModel.resetearEstadoOperacion()
//                // Recargamos los detalles para obtener la venta actualizada
//                viewModel.cargarDetallesVenta(idVenta)
//            }
//            is EstadoOperacion.Error -> {
//                val mensaje = (estadoOperacion as EstadoOperacion.Error).mensaje
//                snackbarHostState.showSnackbar(mensaje)
//                viewModel.resetearEstadoOperacion()
//            }
//            else -> {}
//        }
//    }
//
//    // ==================== UI ====================
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Detalle Venta #$idVenta") },
//                navigationIcon = {
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
//                    }
//                },
//                actions = {
//                    // Botón para cambiar estado (solo si la venta no está cancelada ni lista)
//                    if (ventaActual != null && !ventaActual!!.estaCancelada() && !ventaActual!!.estaLista()) {
//                        IconButton(onClick = { mostrarDialogoCambioEstado = true }) {
//                            Icon(Icons.Default.Edit, "Cambiar estado")
//                        }
//                    }
//                },
//                colors = TopAppBarDefaults.topAppBarColors(
//                    containerColor = MaterialTheme.colorScheme.primaryContainer,
//                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
//                )
//            )
//        },
//        snackbarHost = { SnackbarHost(snackbarHostState) }
//    ) { paddingValues ->
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(paddingValues)
//        ) {
//            when (val estado = estadoDetalles) {
//                is EstadoDetalles.Inicial -> {
//                    // Estado inicial (antes de cargar)
//                    CircularProgressIndicator(
//                        modifier = Modifier.align(Alignment.Center)
//                    )
//                }
//
//                is EstadoDetalles.Cargando -> {
//                    // Estado de carga
//                    CircularProgressIndicator(
//                        modifier = Modifier.align(Alignment.Center)
//                    )
//                }
//
//                is EstadoDetalles.Exitoso -> {
//                    // Estado exitoso: mostramos los detalles
//                    val detalles = estado.detalles
//
//                    if (detalles.isEmpty()) {
//                        // Si no hay detalles (caso raro), mostramos mensaje
//                        Column(
//                            modifier = Modifier
//                                .fillMaxSize()
//                                .padding(16.dp),
//                            horizontalAlignment = Alignment.CenterHorizontally,
//                            verticalArrangement = Arrangement.Center
//                        ) {
//                            Icon(
//                                Icons.Default.Warning,
//                                null,
//                                modifier = Modifier.size(64.dp),
//                                tint = MaterialTheme.colorScheme.error
//                            )
//                            Spacer(modifier = Modifier.height(16.dp))
//                            Text("No se encontraron detalles para esta venta")
//                        }
//                    } else {
//                        // Mostramos los detalles de la venta
//                        ContenidoDetalleVenta(
//                            detalles = detalles,
//                            onVentaCargada = { venta ->
//                                ventaActual = venta
//                            }
//                        )
//                    }
//                }
//
//                is EstadoDetalles.Error -> {
//                    // Estado de error
//                    Column(
//                        modifier = Modifier
//                            .fillMaxSize()
//                            .padding(16.dp),
//                        horizontalAlignment = Alignment.CenterHorizontally,
//                        verticalArrangement = Arrangement.Center
//                    ) {
//                        Icon(
//                            Icons.Default.Warning,
//                            null,
//                            modifier = Modifier.size(64.dp),
//                            tint = MaterialTheme.colorScheme.error
//                        )
//                        Spacer(modifier = Modifier.height(16.dp))
//                        Text(
//                            text = "Error al cargar detalles",
//                            style = MaterialTheme.typography.titleMedium,
//                            color = MaterialTheme.colorScheme.error
//                        )
//                        Spacer(modifier = Modifier.height(8.dp))
//                        Text(text = estado.mensaje)
//                        Spacer(modifier = Modifier.height(16.dp))
//                        Button(onClick = { viewModel.cargarDetallesVenta(idVenta) }) {
//                            Text("Reintentar")
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    // ==================== DIÁLOGO DE CAMBIO DE ESTADO ====================
//
//    if (mostrarDialogoCambioEstado && ventaActual != null) {
//        DialogoCambioEstado(
//            venta = ventaActual!!,
//            onDismiss = {
//                mostrarDialogoCambioEstado = false
//            },
//            onConfirmar = { nuevoEstado, razon ->
//                viewModel.actualizarEstadoVenta(
//                    idVenta = ventaActual!!.idVenta,
//                    nuevoEstado = nuevoEstado,
//                    idDueno = idDueno,
//                    razonCancelado = razon
//                )
//                mostrarDialogoCambioEstado = false
//            }
//        )
//    }
//}
//
///**
// * Contenido principal de los detalles de venta.
// *
// * Muestra la información de la venta y la lista de productos.
// *
// * @param detalles Lista de detalles de venta
// * @param onVentaCargada Callback para notificar que se cargó la venta
// */
//@Composable
//private fun ContenidoDetalleVenta(
//    detalles: List<DetalleVenta>,
//    onVentaCargada: (Venta) -> Unit
//) {
//    // Por ahora, construimos una venta ficticia para mostrar la info
//    // En una implementación real, deberías obtener la venta completa del backend
//    // o pasarla como argumento desde la pantalla anterior
//
//    // Calculamos el total sumando los subtotales
//    val total = detalles.sumOf { it.subtotal.toDouble() }.toFloat()
//
//    LazyColumn(
//        modifier = Modifier.fillMaxSize(),
//        contentPadding = PaddingValues(16.dp),
//        verticalArrangement = Arrangement.spacedBy(12.dp)
//    ) {
//        // Card con información general de la venta
//        item {
//            InformacionVentaCard(
//                idVenta = detalles.firstOrNull()?.idVenta ?: 0,
//                total = total
//            )
//        }
//
//        // Header de la lista de productos
//        item {
//            Text(
//                text = "Productos (${detalles.size})",
//                style = MaterialTheme.typography.titleLarge,
//                fontWeight = FontWeight.Bold,
//                modifier = Modifier.padding(vertical = 8.dp)
//            )
//        }
//
//        // Lista de productos
//        items(detalles) { detalle ->
//            DetalleProductoCard(detalle = detalle)
//        }
//
//        // Card con el total final
//        item {
//            TotalVentaCard(total = total)
//        }
//    }
//}
//
///**
// * Card con información general de la venta.
// *
// * @param idVenta ID de la venta
// * @param total Total de la venta
// */
//@Composable
//private fun InformacionVentaCard(
//    idVenta: Int,
//    total: Float
//) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.primaryContainer
//        )
//    ) {
//        Column(
//            modifier = Modifier.padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            Text(
//                text = "Información de Venta",
//                style = MaterialTheme.typography.titleMedium,
//                fontWeight = FontWeight.Bold
//            )
//
//            Divider()
//
//            // ID de la venta
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                Text(
//                    text = "Número de Venta:",
//                    style = MaterialTheme.typography.bodyMedium
//                )
//                Text(
//                    text = "#$idVenta",
//                    style = MaterialTheme.typography.bodyMedium,
//                    fontWeight = FontWeight.Bold
//                )
//            }
//
//            // Total
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                Text(
//                    text = "Total:",
//                    style = MaterialTheme.typography.bodyMedium
//                )
//                Text(
//                    text = "Bs. ${String.format("%.2f", total)}",
//                    style = MaterialTheme.typography.bodyMedium,
//                    fontWeight = FontWeight.Bold,
//                    color = MaterialTheme.colorScheme.primary
//                )
//            }
//        }
//    }
//}
//
///**
// * Card que muestra el detalle de un producto en la venta.
// *
// * @param detalle Detalle de venta a mostrar
// */
//@Composable
//private fun DetalleProductoCard(detalle: DetalleVenta) {
//    Card(
//        modifier = Modifier.fillMaxWidth()
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Column(
//                modifier = Modifier.weight(1f)
//            ) {
//                // ID del producto
//                Text(
//                    text = "Producto #${detalle.idProducto}",
//                    style = MaterialTheme.typography.titleSmall,
//                    fontWeight = FontWeight.Bold
//                )
//
//                Spacer(modifier = Modifier.height(4.dp))
//
//                // Cantidad
//                Text(
//                    text = "Cantidad: ${detalle.cantidad}",
//                    style = MaterialTheme.typography.bodyMedium,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                )
//            }
//
//            // Subtotal
//            Text(
//                text = "Bs. ${detalle.subtotalFormateado()}",
//                style = MaterialTheme.typography.titleMedium,
//                fontWeight = FontWeight.Bold,
//                color = MaterialTheme.colorScheme.primary
//            )
//        }
//    }
//}
//
///**
// * Card con el total final de la venta.
// *
// * @param total Total de la venta
// */
//@Composable
//private fun TotalVentaCard(total: Float) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.primary
//        )
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Text(
//                text = "TOTAL:",
//                style = MaterialTheme.typography.titleLarge,
//                fontWeight = FontWeight.Bold,
//                color = MaterialTheme.colorScheme.onPrimary
//            )
//
//            Text(
//                text = "Bs. ${String.format("%.2f", total)}",
//                style = MaterialTheme.typography.headlineMedium,
//                fontWeight = FontWeight.Bold,
//                color = MaterialTheme.colorScheme.onPrimary
//            )
//        }
//    }
//}
//
///**
// * Diálogo para cambiar estado de venta.
// * Restaurado aquí de manera exclusiva para la vista de Detalles.
// */
//@Composable
//fun DialogoCambioEstado(
//    venta: Venta,
//    onDismiss: () -> Unit,
//    onConfirmar: (nuevoEstado: Int, razonCancelado: String?) -> Unit
//) {
//    var estadoSeleccionado by remember { mutableStateOf<Int?>(null) }
//    var razonCancelacion by remember { mutableStateOf("") }
//    var mostrarCampoRazon by remember { mutableStateOf(false) }
//
//    AlertDialog(
//        onDismissRequest = onDismiss,
//        title = { Text("Cambiar Estado - Venta #${venta.idVenta}") },
//        text = {
//            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
//                Text("Estado actual: ${venta.obtenerNombreEstado()}")
//
//                Divider()
//
//                Text("Selecciona nuevo estado:", fontWeight = FontWeight.Bold)
//
//                // Opciones según el estado actual
//                if (venta.estaPendiente()) {
//                    TextButton(
//                        onClick = {
//                            estadoSeleccionado = EstadoVenta.EN_PREPARACION
//                            mostrarCampoRazon = false
//                        }
//                    ) {
//                        Text("▶ En Preparación")
//                    }
//                }
//
//                if (venta.estaEnPreparacion()) {
//                    TextButton(
//                        onClick = {
//                            estadoSeleccionado = EstadoVenta.LISTO
//                            mostrarCampoRazon = false
//                        }
//                    ) {
//                        Text("✓ Listo")
//                    }
//                }
//
//                if (!venta.estaCancelada() && !venta.estaLista()) {
//                    TextButton(
//                        onClick = {
//                            estadoSeleccionado = EstadoVenta.CANCELADO
//                            mostrarCampoRazon = true
//                        }
//                    ) {
//                        Text("✗ Cancelar", color = MaterialTheme.colorScheme.error)
//                    }
//                }
//
//                if (mostrarCampoRazon) {
//                    OutlinedTextField(
//                        value = razonCancelacion,
//                        onValueChange = { razonCancelacion = it },
//                        label = { Text("Razón de cancelación *") },
//                        modifier = Modifier.fillMaxWidth()
//                    )
//                }
//            }
//        },
//        confirmButton = {
//            Button(
//                onClick = {
//                    estadoSeleccionado?.let { estado ->
//                        onConfirmar(
//                            estado,
//                            if (mostrarCampoRazon) razonCancelacion else null
//                        )
//                    }
//                },
//                enabled = estadoSeleccionado != null &&
//                        (!mostrarCampoRazon || razonCancelacion.isNotBlank())
//            ) {
//                Text("Confirmar")
//            }
//        },
//        dismissButton = {
//            TextButton(onClick = onDismiss) {
//                Text("Cancelar")
//            }
//        }
//    )
//}
