package com.dutech.kioskoauthmanager.presentation.Auditoria

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.dutech.kioskoauthmanager.domain.model.Auditoria
import com.dutech.kioskoauthmanager.domain.model.TablaAuditoria
import com.dutech.kioskoauthmanager.domain.model.TipoAccionAuditoria

/**
 * Pantalla de auditoría que muestra el historial de acciones del dueño.
 *
 * Esta pantalla está diseñada para ser **abstracta y legible** para el dueño del negocio.
 * No muestra términos técnicos de SQL ni detalles de implementación.
 *
 * Características:
 * - Muestra acciones con emojis y texto descriptivo
 * - Parsea detalles JSON a formato legible
 * - Permite filtrar por tipo de acción y tabla
 * - Agrupa acciones por fecha
 * - Muestra estadísticas resumidas
 *
 * @param navController Controlador de navegación
 * @param idDueno ID del dueño actual
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditoriaScreen(
    navController: NavController,
    idDueno: Int
) {
    // ==================== SETUP DE VIEWMODEL ====================

    val context = LocalContext.current
    val repositoryProvider = remember { RepositoryProvider.getInstance(context) }

    val viewModel: AuditoriaViewModel = viewModel(
        factory = repositoryProvider.auditoriaViewModelFactory()
    )

    // ==================== ESTADOS ====================

    val auditoriasVisibles by viewModel.auditoriasVisibles.collectAsState()
    val estaCargando by viewModel.estaCargando.collectAsState()
    val mensajeError by viewModel.mensajeError.collectAsState()
    val filtroTipo by viewModel.filtroTipo.collectAsState()
    val filtroTabla by viewModel.filtroTabla.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var mostrarFiltros by remember { mutableStateOf(false) }
    var mostrarEstadisticas by remember { mutableStateOf(false) }

    // ==================== EFECTOS ====================

    LaunchedEffect(Unit) {
        viewModel.cargarAcciones(idDueno)
    }

    LaunchedEffect(mensajeError) {
        mensajeError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarError()
        }
    }

    // ==================== UI ====================

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de Actividad") },
                actions = {
                    // Botón de estadísticas
                    IconButton(onClick = { mostrarEstadisticas = !mostrarEstadisticas }) {
                        Icon(Icons.Default.DateRange, "Estadísticas")
                    }
                    // Botón de filtros
                    IconButton(onClick = { mostrarFiltros = !mostrarFiltros }) {
                        Icon(
                            imageVector = if (filtroTipo != TipoAccionAuditoria.TODAS ||
                                filtroTabla != TablaAuditoria.TODAS)
                                Icons.Default.FilterAlt
                            else
                                Icons.Default.FilterAltOff,
                            contentDescription = "Filtros"
                        )
                    }
                    // Botón de recargar
                    IconButton(onClick = { viewModel.recargarAcciones(idDueno) }) {
                        Icon(Icons.Default.Refresh, "Recargar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                estaCargando -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                auditoriasVisibles.isEmpty() -> {
                    EmptyStateAuditoria(
                        hasFiltros = filtroTipo != TipoAccionAuditoria.TODAS ||
                                filtroTabla != TablaAuditoria.TODAS,
                        onLimpiarFiltros = { viewModel.limpiarFiltros() }
                    )
                }

                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Panel de estadísticas expandible
                        AnimatedVisibility(
                            visible = mostrarEstadisticas,
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            EstadisticasCard(viewModel.obtenerEstadisticas())
                        }

                        // Panel de filtros expandible
                        AnimatedVisibility(
                            visible = mostrarFiltros,
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            FiltrosPanel(
                                filtroTipo = filtroTipo,
                                filtroTabla = filtroTabla,
                                onCambiarTipo = { viewModel.cambiarFiltroTipo(it) },
                                onCambiarTabla = { viewModel.cambiarFiltroTabla(it) },
                                onLimpiar = { viewModel.limpiarFiltros() }
                            )
                        }

                        // Lista de auditorías agrupadas por fecha
                        ListaAuditoriasPorFecha(
                            auditorias = auditoriasVisibles,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

/**
 * Card de estadísticas resumidas.
 */
@Composable
fun EstadisticasCard(estadisticas: EstadisticasAuditoria) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Resumen de Actividad",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EstadisticaItem("Total", estadisticas.total.toString(), "📊")
                EstadisticaItem("Tuyas", estadisticas.accionesUsuario.toString(), "👤")
                EstadisticaItem("Sistema", estadisticas.accionesSistema.toString(), "🤖")
                EstadisticaItem("Críticas", estadisticas.accionesCriticas.toString(), "⚠️")
            }
        }
    }
}

@Composable
fun EstadisticaItem(label: String, value: String, emoji: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = emoji, style = MaterialTheme.typography.titleLarge)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Panel de filtros.
 */
@Composable
fun FiltrosPanel(
    filtroTipo: TipoAccionAuditoria,
    filtroTabla: TablaAuditoria,
    onCambiarTipo: (TipoAccionAuditoria) -> Unit,
    onCambiarTabla: (TablaAuditoria) -> Unit,
    onLimpiar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filtros",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onLimpiar) {
                    Text("Limpiar todo")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Filtro por tipo
            Text(
                text = "Tipo de acción:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TipoAccionAuditoria.values().forEach { tipo ->
                    FilterChip(
                        selected = filtroTipo == tipo,
                        onClick = { onCambiarTipo(tipo) },
                        label = { Text(tipo.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Filtro por tabla
            Text(
                text = "Módulo:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TablaAuditoria.values().take(4).forEach { tabla ->
                    FilterChip(
                        selected = filtroTabla == tabla,
                        onClick = { onCambiarTabla(tabla) },
                        label = { Text(tabla.name) }
                    )
                }
            }
        }
    }
}

/**
 * Lista de auditorías agrupadas por fecha.
 */
@Composable
fun ListaAuditoriasPorFecha(
    auditorias: List<Auditoria>,
    viewModel: AuditoriaViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Agrupamos por fecha
        val agrupadasPorFecha = auditorias.groupBy {
            it.fecha.split("T").firstOrNull() ?: it.fecha
        }

        agrupadasPorFecha.forEach { (fecha, accionesDia) ->
            // Header de fecha
            item {
                Text(
                    text = formatearFechaGrupo(fecha),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // Acciones de ese día
            items(accionesDia) { auditoria ->
                AuditoriaCard(
                    auditoria = auditoria,
                    detalles = viewModel.parsearDetalle(auditoria.detalle),
                    usuarioDetalle = viewModel.obtenerUsuarioDelDetalle(auditoria.detalle)
                )
            }
        }
    }
}

/**
 * Card individual de auditoría (abstracta y legible).
 */
@Composable
fun AuditoriaCard(
    auditoria: Auditoria,
    detalles: List<Pair<String, String>>,
    usuarioDetalle: String?
) {
    var expandido by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (auditoria.esAccionCritica())
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
            else if (auditoria.esAccionDelSistema())
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Cabecera
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Emoji de la acción
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = auditoria.obtenerEmoji(),
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    Column {
                        Text(
                            text = auditoria.obtenerTextoAccion(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = auditoria.obtenerNombreTablaLegible(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = auditoria.obtenerFechaLegible().split(" ").getOrNull(1) ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (auditoria.esAccionDelSistema()) {
                        Text(
                            text = "Sistema",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            // Detalles expandibles
            if (detalles.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = { expandido = !expandido },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (expandido) "Ocultar detalles" else "Ver detalles")
                    Icon(
                        imageVector = if (expandido) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                }

                AnimatedVisibility(visible = expandido) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        detalles.forEach { (clave, valor) ->
                            DetalleItem(clave, valor)
                        }

                        // Mostramos el usuario si existe y no es del sistema
                        if (!auditoria.esAccionDelSistema() && usuarioDetalle != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Realizado por: $usuarioDetalle",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetalleItem(clave: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "$clave:",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(100.dp)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
    }
}

/**
 * Estado vacío.
 */
@Composable
fun EmptyStateAuditoria(
    hasFiltros: Boolean,
    onLimpiarFiltros: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.History,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (hasFiltros)
                "No hay acciones con estos filtros"
            else
                "No hay actividad registrada",
            style = MaterialTheme.typography.titleMedium
        )

        if (hasFiltros) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onLimpiarFiltros) {
                Text("Limpiar filtros")
            }
        }
    }
}

/**
 * Formatea una fecha de grupo.
 */
fun formatearFechaGrupo(fecha: String): String {
    return try {
        val partes = fecha.split("-")
        if (partes.size != 3) return fecha

        val dia = partes[2]
        val mes = partes[1]
        val anio = partes[0]

        "$dia/$mes/$anio"
    } catch (e: Exception) {
        fecha
    }
}