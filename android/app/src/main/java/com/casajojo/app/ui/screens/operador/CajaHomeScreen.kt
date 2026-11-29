package com.casajojo.app.ui.screens.caja

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.casajojo.app.model.EstadoPedido
import com.casajojo.app.model.Pedido
import com.casajojo.app.ui.theme.*
import com.casajojo.app.viewmodel.CajaViewModel

private val GreenListo = Color(0xFF2E7D32)
private val GreenListoTexto = Color(0xFF81C784)

private data class BotonEstadoConfig(
    val texto: String,
    val icono: ImageVector,
    val fondo: Color,
    val contenido: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CajaScreen(
    cajaViewModel: CajaViewModel = viewModel(),
    onVolverClick: () -> Unit = {}
) {
    val listaPedidos by cajaViewModel.pedidos.collectAsState()
    val filtroActivo by cajaViewModel.filtroEstado.collectAsState()
    val conteos by cajaViewModel.conteosPorEstado.collectAsState()

    val totalGeneral = conteos[null] ?: 0
    val activosCount = totalGeneral - (conteos[EstadoPedido.ENTREGADO] ?: 0)

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Comandas de Caja",
                            color = YellowLogo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = if (activosCount == 1) "1 comanda activa" else "$activosCount comandas activas",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onVolverClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = YellowLogo
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSurface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            BarraFiltrosCaja(
                filtroActivo = filtroActivo,
                obtenerConteo = { estado -> conteos[estado] ?: 0 },
                onSeleccionarFiltro = { cajaViewModel.seleccionarFiltro(it) }
            )

            if (listaPedidos.isEmpty()) {
                EstadoVacioCaja(
                    hayPedidosEnGeneral = totalGeneral > 0,
                    filtroActivo = filtroActivo,
                    onVerTodos = { cajaViewModel.seleccionarFiltro(null) }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = listaPedidos,
                        key = { it.id }
                    ) { pedido ->
                        TarjetaPedidoCaja(
                            pedido = pedido,
                            onAvanzarEstado = { cajaViewModel.avanzarEstado(pedido) },
                            onRetrocederEstado = { cajaViewModel.retrocederEstado(pedido) },
                            onCambiarEstadoDirecto = { nuevoEstado ->
                                cajaViewModel.cambiarEstado(pedido.id, nuevoEstado)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarraFiltrosCaja(
    filtroActivo: EstadoPedido?,
    obtenerConteo: (EstadoPedido?) -> Int,
    onSeleccionarFiltro: (EstadoPedido?) -> Unit
) {
    val opciones = listOf(
        null to "Todos",
        EstadoPedido.RECIBIDO to EstadoPedido.RECIBIDO.etiquetaCorta,
        EstadoPedido.EN_PREPARACION to EstadoPedido.EN_PREPARACION.etiquetaCorta,
        EstadoPedido.LISTO to EstadoPedido.LISTO.etiquetaCorta,
        EstadoPedido.ENTREGADO to EstadoPedido.ENTREGADO.etiquetaCorta
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(opciones) { opcion ->
            val estado = opcion.first
            val titulo = opcion.second
            val cantidad = obtenerConteo(estado)
            val seleccionado = filtroActivo == estado

            FilterChip(
                selected = seleccionado,
                onClick = { onSeleccionarFiltro(estado) },
                label = {
                    Text(
                        text = "$titulo ($cantidad)",
                        fontSize = 12.sp,
                        fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = YellowLogo,
                    selectedLabelColor = DarkBackground,
                    containerColor = DarkSurface,
                    labelColor = TextMuted
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = seleccionado,
                    borderColor = TextMuted.copy(alpha = 0.25f),
                    selectedBorderColor = YellowLogo
                )
            )
        }
    }
}

@Composable
private fun EstadoVacioCaja(
    hayPedidosEnGeneral: Boolean,
    filtroActivo: EstadoPedido?,
    onVerTodos: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ReceiptLong,
                contentDescription = null,
                tint = TextMuted.copy(alpha = 0.5f),
                modifier = Modifier.size(56.dp)
            )
            Text(
                text = if (!hayPedidosEnGeneral) {
                    "No hay comandas ingresadas por el momento."
                } else {
                    "No hay comandas en estado \"${filtroActivo?.etiqueta ?: ""}\"."
                },
                color = TextMuted,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            if (hayPedidosEnGeneral && filtroActivo != null) {
                TextButton(onClick = onVerTodos) {
                    Text(
                        text = "Ver todas las comandas",
                        color = YellowLogo,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun TarjetaPedidoCaja(
    pedido: Pedido,
    onAvanzarEstado: () -> Unit,
    onRetrocederEstado: () -> Unit,
    onCambiarEstadoDirecto: (EstadoPedido) -> Unit
) {
    val context = LocalContext.current
    var menuOpcionesAbierto by remember { mutableStateOf(false) }

    val esEntregado = pedido.estado == EstadoPedido.ENTREGADO
    val totalCalculado = pedido.platosSeleccionados.sumOf { it.precio }
    val numeroComanda = "#${pedido.id.toString().padStart(2, '0')}"

    val colorAcentoEstado = when (pedido.estado) {
        EstadoPedido.RECIBIDO -> OrangePrimary
        EstadoPedido.EN_PREPARACION -> YellowLogo
        EstadoPedido.LISTO -> GreenListo
        EstadoPedido.ENTREGADO -> TextMuted
    }

    val colorFondoBadge = when (pedido.estado) {
        EstadoPedido.RECIBIDO -> OrangePrimary.copy(alpha = 0.2f)
        EstadoPedido.EN_PREPARACION -> YellowLogo.copy(alpha = 0.2f)
        EstadoPedido.LISTO -> GreenListo.copy(alpha = 0.28f)
        EstadoPedido.ENTREGADO -> DarkBackground
    }

    val colorTextoBadge = when (pedido.estado) {
        EstadoPedido.RECIBIDO -> OrangePrimary
        EstadoPedido.EN_PREPARACION -> YellowLogo
        EstadoPedido.LISTO -> GreenListoTexto
        EstadoPedido.ENTREGADO -> TextMuted
    }

    val configBoton = when (pedido.estado) {
        EstadoPedido.RECIBIDO -> BotonEstadoConfig(
            texto = "Iniciar Preparación",
            icono = Icons.Default.Restaurant,
            fondo = OrangePrimary,
            contenido = TextWhite
        )
        EstadoPedido.EN_PREPARACION -> BotonEstadoConfig(
            texto = "Marcar Listo",
            icono = Icons.Default.CheckCircle,
            fondo = YellowLogo,
            contenido = DarkBackground
        )
        EstadoPedido.LISTO -> BotonEstadoConfig(
            texto = "Marcar Entregado",
            icono = Icons.Default.DoneAll,
            fondo = GreenListo,
            contenido = TextWhite
        )
        EstadoPedido.ENTREGADO -> BotonEstadoConfig(
            texto = "Entregado",
            icono = Icons.Default.CheckCircle,
            fondo = DarkBackground,
            contenido = TextMuted
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (esEntregado) 0.68f else 1f),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = if (esEntregado) null else BorderStroke(1.dp, colorAcentoEstado.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = DarkSurfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = numeroComanda,
                            color = TextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Hora retiro",
                            tint = YellowLogo,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${pedido.horaRetiro} hrs",
                            color = YellowLogo,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = colorFondoBadge,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = pedido.estado.etiqueta.uppercase(),
                            color = colorTextoBadge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { menuOpcionesAbierto = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Corregir estado",
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = menuOpcionesAbierto,
                            onDismissRequest = { menuOpcionesAbierto = false },
                            modifier = Modifier.background(DarkSurfaceVariant)
                        ) {
                            pedido.estado.estadoAnterior()?.let { estadoAnterior ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Volver a ${estadoAnterior.etiqueta}",
                                            color = YellowLogo,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Undo,
                                            contentDescription = null,
                                            tint = YellowLogo,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    onClick = {
                                        menuOpcionesAbierto = false
                                        onRetrocederEstado()
                                    }
                                )
                                HorizontalDivider(color = TextMuted.copy(alpha = 0.2f))
                            }

                            EstadoPedido.entries
                                .filter { it != pedido.estado }
                                .forEach { destino ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Cambiar a ${destino.etiqueta}",
                                                color = TextWhite,
                                                fontSize = 13.sp
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = TextMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        onClick = {
                                            menuOpcionesAbierto = false
                                            onCambiarEstadoDirecto(destino)
                                        }
                                    )
                                }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            BarraProgresoPedido(estadoActual = pedido.estado)

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = pedido.nombreCliente,
                    color = TextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        if (pedido.telefonoCliente.isNotBlank()) {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${pedido.telefonoCliente}"))
                            context.startActivity(intent)
                        }
                    }
                    .padding(vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = "Llamar cliente",
                    tint = YellowLogo,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "+569 ${pedido.telefonoCliente}  (Llamar)",
                    color = YellowLogo,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = TextMuted.copy(alpha = 0.2f)
            )

            Text(
                text = "Detalle del Pedido (${pedido.platosSeleccionados.size})",
                color = TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            pedido.platosSeleccionados.forEach { plato ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "• ${plato.nombre}",
                        color = TextWhite,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$${plato.precio}",
                        color = TextMuted,
                        fontSize = 14.sp
                    )
                }
            }

            if (pedido.observaciones.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = OrangePrimary.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, OrangePrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Observación alimentaria",
                            tint = OrangePrimary,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(16.dp)
                        )
                        Text(
                            text = "Obs: ${pedido.observaciones}",
                            color = OrangeSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = TextMuted.copy(alpha = 0.2f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total", color = TextMuted, fontSize = 11.sp)
                    Text(
                        text = "$$totalCalculado",
                        color = YellowLogo,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Button(
                    onClick = onAvanzarEstado,
                    enabled = !esEntregado,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = configBoton.fondo,
                        contentColor = configBoton.contenido,
                        disabledContainerColor = DarkBackground,
                        disabledContentColor = TextMuted
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = configBoton.icono,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = configBoton.texto,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun BarraProgresoPedido(estadoActual: EstadoPedido) {
    val colorActivo = when (estadoActual) {
        EstadoPedido.RECIBIDO -> OrangePrimary
        EstadoPedido.EN_PREPARACION -> YellowLogo
        EstadoPedido.LISTO -> GreenListo
        EstadoPedido.ENTREGADO -> TextMuted
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        EstadoPedido.entries.forEach { paso ->
            val completado = paso.paso <= estadoActual.paso
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (completado) colorActivo else DarkSurfaceVariant)
            )
        }
    }
}