package com.dutech.kioskoauthmanager.presentation.Venta

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.dutech.kioskoauthmanager.di.RepositoryProvider
import com.dutech.kioskoauthmanager.domain.model.DetalleVenta
import com.dutech.kioskoauthmanager.domain.model.EstadoVenta
import com.dutech.kioskoauthmanager.domain.model.Venta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleVentaScreen(
    navController: NavController,
    idVenta: Int,
    idDueno: Int
) {
    // ==================== LÓGICA INTOCABLE (Respetada exactamente igual) ====================
    val context = LocalContext.current
    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }
    val viewModel: VentaViewModel = viewModel(factory = repositoryProvider.ventaViewModelFactory())

    val estadoDetalles by viewModel.estadoDetalles.collectAsState()
    val estadoOperacion by viewModel.estadoOperacion.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var ventaActual by remember { mutableStateOf<Venta?>(null) }
    var mostrarDialogoCambioEstado by remember { mutableStateOf(false) }

    LaunchedEffect(idVenta) { viewModel.cargarDetallesVenta(idVenta) }

    LaunchedEffect(estadoOperacion) {
        when (estadoOperacion) {
            is EstadoOperacion.Exitoso -> {
                snackbarHostState.showSnackbar("Estado actualizado exitosamente")
                viewModel.resetearEstadoOperacion()
                viewModel.cargarDetallesVenta(idVenta)
            }
            is EstadoOperacion.Error -> {
                val mensaje = (estadoOperacion as EstadoOperacion.Error).mensaje
                snackbarHostState.showSnackbar(mensaje)
                viewModel.resetearEstadoOperacion()
            }
            else -> {}
        }
    }
    // =========================================================================================

    // Recuperamos la Venta completa desde el estadoLista del ViewModel para enriquecer la cabecera
    val estadoLista by viewModel.estadoLista.collectAsState()
    LaunchedEffect(estadoLista, idVenta) {
        if (estadoLista is EstadoLista.Exitoso) {
            val ventaEncontrada = (estadoLista as EstadoLista.Exitoso).ventas.find { it.idVenta == idVenta }
            if (ventaEncontrada != null) ventaActual = ventaEncontrada
        } else if (estadoLista is EstadoLista.Inicial) {
            // Si llegamos aquí directo, forzamos la carga para obtener la info de la Venta
            viewModel.cargarVentasHoy()
        }
    }

    // ==================== UI ====================
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Detalle de Pedido", style = MaterialTheme.typography.titleMedium)
                        if (ventaActual != null) {
                            Text(
                                text = ventaActual!!.obtenerNombreEstado(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text("#$idVenta", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                },
                actions = {
                    if (ventaActual != null && !ventaActual!!.estaCancelada() && !ventaActual!!.estaLista()) {
                        FilledTonalIconButton(
                            onClick = { mostrarDialogoCambioEstado = true },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        ) {
                            Icon(Icons.Rounded.Edit, "Cambiar estado")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (val estado = estadoDetalles) {
                is EstadoDetalles.Inicial, is EstadoDetalles.Cargando -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is EstadoDetalles.Exitoso -> {
                    val detalles = estado.detalles
                    if (detalles.isEmpty()) {
                        EmptyStateView()
                    } else {
                        ContenidoDetalleVenta(detalles = detalles, ventaActual = ventaActual, idVentaFallback = idVenta)
                    }
                }
                is EstadoDetalles.Error -> {
                    ErrorStateView(mensaje = estado.mensaje) { viewModel.cargarDetallesVenta(idVenta) }
                }
            }
        }
    }

    if (mostrarDialogoCambioEstado && ventaActual != null) {
        DialogoCambioEstado(
            venta = ventaActual!!,
            onDismiss = { mostrarDialogoCambioEstado = false },
            onConfirmar = { nuevoEstado, razon ->
                viewModel.actualizarEstadoVenta(ventaActual!!.idVenta, nuevoEstado, idDueno, razon)
                mostrarDialogoCambioEstado = false
            }
        )
    }
}

@Composable
private fun ContenidoDetalleVenta(
    detalles: List<DetalleVenta>,
    ventaActual: Venta?,
    idVentaFallback: Int
) {
    val total = detalles.sumOf { it.subtotal.toDouble() }.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TARJETA 1: INFO ENRIQUECIDA DEL PEDIDO
        item {
            InformacionVentaCard(ventaActual = ventaActual, idVentaFallback = idVentaFallback)
        }

        // TARJETA 2: TICKET DE PRODUCTOS
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Productos (${detalles.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)

                    // Iteramos sobre los detalles
                    detalles.forEach { detalle ->
                        DetalleProductoItem(detalle = detalle)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

                    TotalVentaRow(total = total)
                }
            }
        }
    }
}

@Composable
private fun InformacionVentaCard(ventaActual: Venta?, idVentaFallback: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Fila 1: ID y Estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Orden", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "#${ventaActual?.idVenta ?: idVentaFallback}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (ventaActual != null) {
                    BadgeEstado(estado = ventaActual.estado, nombre = ventaActual.obtenerNombreEstado())
                }
            }

            // Fila 2: Detalles extra (Fecha, Hora, Forma de Pago)
            if (ventaActual != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    InfoIconItem(icono = Icons.Rounded.CalendarToday, valor = ventaActual.fechaVenta)
                    InfoIconItem(icono = Icons.Rounded.AccessTime, valor = ventaActual.horaVenta)

                    val iconoPago = if (ventaActual.fueQR()) Icons.Rounded.QrCode else Icons.Rounded.Payments
                    InfoIconItem(icono = iconoPago, valor = ventaActual.obtenerNombreFormaPago())
                }
            }
        }
    }
}

@Composable
private fun DetalleProductoItem(detalle: DetalleVenta) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            // Badge Circular para Cantidad
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${detalle.cantidad}x",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                // Nombre del producto (Usamos el ID ya que es lo que provee el modelo)
                Text(
                    text = "Producto #${detalle.idProducto}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                // Utilizamos el métod0 nativo del modelo de Dominio
                Text(
                    text = "Bs. ${detalle.precioUnitarioFormateado()} c/u",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Subtotal usando el métod0 nativo del modelo
        Text(
            text = "Bs. ${detalle.subtotalFormateado()}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun InfoIconItem(icono: androidx.compose.ui.graphics.vector.ImageVector, valor: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun BadgeEstado(estado: Int, nombre: String) {
    val (bgColor, textColor) = when (estado) {
        EstadoVenta.PENDIENTE -> Color(0xFFFFF3E0) to Color(0xFFE65100)      // Naranja
        EstadoVenta.EN_PREPARACION -> Color(0xFFE3F2FD) to Color(0xFF1565C0) // Azul
        EstadoVenta.LISTO -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)          // Verde
        EstadoVenta.CANCELADO -> Color(0xFFFFEBEE) to Color(0xFFC62828)      // Rojo
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = nombre.uppercase(),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            color = textColor
        )
    }
}

@Composable
private fun TotalVentaRow(total: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "TOTAL A PAGAR",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Bs. ${String.format("%.2f", total)}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

// ==================== DIÁLOGO REDISEÑADO ====================

@Composable
fun DialogoCambioEstado(
    venta: Venta,
    onDismiss: () -> Unit,
    onConfirmar: (nuevoEstado: Int, razonCancelado: String?) -> Unit
) {
    var estadoSeleccionado by remember { mutableStateOf<Int?>(null) }
    var razonCancelacion by remember { mutableStateOf("") }
    var mostrarCampoRazon by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Actualizar Estado",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Estado actual: ${venta.obtenerNombreEstado()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (venta.estaPendiente()) {
                    OpcionEstadoItem(
                        texto = "En Preparación",
                        icono = Icons.Rounded.OutdoorGrill,
                        seleccionado = estadoSeleccionado == EstadoVenta.EN_PREPARACION,
                        onClick = {
                            estadoSeleccionado = EstadoVenta.EN_PREPARACION
                            mostrarCampoRazon = false
                        }
                    )
                }

                if (venta.estaEnPreparacion()) {
                    OpcionEstadoItem(
                        texto = "Listo para entregar",
                        icono = Icons.Rounded.CheckCircle,
                        seleccionado = estadoSeleccionado == EstadoVenta.LISTO,
                        onClick = {
                            estadoSeleccionado = EstadoVenta.LISTO
                            mostrarCampoRazon = false
                        }
                    )
                }

                if (!venta.estaCancelada() && !venta.estaLista()) {
                    OpcionEstadoItem(
                        texto = "Cancelar Pedido",
                        icono = Icons.Rounded.Cancel,
                        isError = true,
                        seleccionado = estadoSeleccionado == EstadoVenta.CANCELADO,
                        onClick = {
                            estadoSeleccionado = EstadoVenta.CANCELADO
                            mostrarCampoRazon = true
                        }
                    )
                }

                AnimatedVisibility(
                    visible = mostrarCampoRazon,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    OutlinedTextField(
                        value = razonCancelacion,
                        onValueChange = { razonCancelacion = it },
                        label = { Text("Razón de cancelación *") },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        singleLine = true,
                        isError = razonCancelacion.isBlank()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    estadoSeleccionado?.let { estado ->
                        onConfirmar(estado, if (mostrarCampoRazon) razonCancelacion else null)
                    }
                },
                enabled = estadoSeleccionado != null && (!mostrarCampoRazon || razonCancelacion.isNotBlank()),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Atrás") }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun OpcionEstadoItem(
    texto: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    seleccionado: Boolean,
    isError: Boolean = false,
    onClick: () -> Unit
) {
    val containerColor = if (seleccionado) {
        if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
    } else MaterialTheme.colorScheme.surface

    val contentColor = if (seleccionado) {
        if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(
                width = 1.dp,
                color = if (seleccionado) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icono, contentDescription = null, tint = contentColor)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
            color = contentColor
        )
    }
}

// --- Vistas Auxiliares ---
@Composable
private fun EmptyStateView() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.Receipt, contentDescription = null, modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.surfaceTint.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(16.dp))
        Text("No hay detalles registrados", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ErrorStateView(mensaje: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Ocurrió un problema", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(mensaje, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) { Text("Reintentar") }
    }
}