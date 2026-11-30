package com.casajojo.app.ui.screens.admin

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.casajojo.app.R
import com.casajojo.app.data.remote.dto.MenuDetalleResponseDto
import com.casajojo.app.model.Plato
import com.casajojo.app.ui.theme.DarkBackground
import com.casajojo.app.ui.theme.DarkSurface
import com.casajojo.app.ui.theme.ErrorRed
import com.casajojo.app.ui.theme.TextMuted
import com.casajojo.app.ui.theme.TextWhite
import com.casajojo.app.ui.theme.YellowLogo
import com.casajojo.app.viewmodel.AdminViewModel
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: AdminViewModel = viewModel(),
    onExplorarRecetasClick: () -> Unit = {}
) {
    val listaPlatos by viewModel.listaPlatos.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    val fechaSeleccionada by viewModel.fechaSeleccionada.collectAsState()
    val menuActual by viewModel.menuActual.collectAsState()
    val detalles by viewModel.detalles.collectAsState()
    val jornadaConsultada by viewModel.jornadaConsultada.collectAsState()

    val menu = menuActual

    val hoy = LocalDate.now(ZoneId.of("America/Santiago"))
    val manana = hoy.plusDays(1)
    val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    var platoEditar by remember { mutableStateOf<Plato?>(null) }
    var platoAgregar by remember { mutableStateOf<Plato?>(null) }
    var platoEliminar by remember { mutableStateOf<Plato?>(null) }

    var detalleEditar by remember {
        mutableStateOf<MenuDetalleResponseDto?>(null)
    }

    var confirmarCierre by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo),
                                contentDescription = "Logo La Casa De JoJo",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp),
                                contentScale = ContentScale.Fit
                            )
                        }

                        Text(
                            text = "Panel Administrador",
                            color = YellowLogo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurface
                )
            )
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {

            // ESTADO DE LAS OPERACIONES
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TextButton(
                        onClick = { viewModel.cargarPlatos() },
                        enabled = !cargando
                    ) {
                        Text("Actualizar datos", color = YellowLogo)
                    }

                    if (cargando) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = YellowLogo,
                            trackColor = DarkSurface
                        )

                        Text(
                            text = "Procesando solicitud...",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }

                    error?.let {
                        Text(
                            text = it,
                            color = ErrorRed,
                            fontSize = 13.sp
                        )
                    }

                    mensaje?.let {
                        Text(
                            text = it,
                            color = Color(0xFF81C784),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // ACCESO A LA API EXTERNA DE RECETAS
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = DarkSurface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Inspiración de Recetas",
                            color = YellowLogo,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Descubre nuevas ideas para los próximos menús.",
                            color = TextMuted,
                            fontSize = 13.sp
                        )

                        Button(
                            onClick = onExplorarRecetasClick,
                            enabled = !cargando,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = YellowLogo,
                                contentColor = DarkBackground
                            )
                        ) {
                            Text(
                                text = "Explorar Recetas",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }


            // SECCIÓN 1: ADMINISTRACIÓN DEL MENÚ DIARIO
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = DarkSurface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            text = "Menú del Día",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "Hoy" to hoy,
                                "Mañana" to manana
                            ).forEach { (etiqueta, fecha) ->

                                FilterChip(
                                    selected = fechaSeleccionada == fecha,
                                    enabled = !cargando,
                                    onClick = {
                                        viewModel.seleccionarFecha(fecha)
                                    },
                                    label = { Text(etiqueta) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = YellowLogo,
                                        selectedLabelColor = DarkBackground,
                                        containerColor = DarkBackground,
                                        labelColor = TextMuted
                                    )
                                )
                            }
                        }

                        Text(
                            text = "Fecha: ${fechaSeleccionada.format(formatoFecha)}",
                            color = YellowLogo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        HorizontalDivider(
                            color = TextMuted.copy(alpha = 0.2f)
                        )

                        if (!jornadaConsultada) {

                            Text(
                                text = if (cargando) {
                                    "Consultando jornada..."
                                } else {
                                    "Actualiza los datos para consultar la jornada."
                                },
                                color = TextMuted,
                                fontSize = 13.sp
                            )

                        } else if (menu == null) {

                            Text(
                                text = "No existe un menú para esta jornada.",
                                color = TextMuted,
                                fontSize = 13.sp
                            )

                            Button(
                                onClick = { viewModel.crearMenu() },
                                enabled = !cargando,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = YellowLogo,
                                    contentColor = DarkBackground
                                )
                            ) {
                                Text(
                                    text = "Crear Menú",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                        } else {

                            Text(
                                text = "Menú #${menu.idMenu}",
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Estado: ${menu.estado}",
                                color = if (menu.estado == "PUBLICADO") {
                                    Color(0xFF81C784)
                                } else {
                                    YellowLogo
                                },
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Platos incorporados: ${detalles.size}",
                                color = TextMuted,
                                fontSize = 13.sp
                            )

                            when (menu.estado) {

                                "BORRADOR" -> {

                                    Text(
                                        text = "Agrega platos desde el catálogo antes de publicar.",
                                        color = TextMuted,
                                        fontSize = 12.sp
                                    )

                                    Button(
                                        onClick = {
                                            viewModel.publicarMenu()
                                        },
                                        enabled = !cargando &&
                                                detalles.any { detalle ->
                                                    detalle.disponible &&
                                                            listaPlatos.any {
                                                                it.id == detalle.idPlato &&
                                                                        it.disponible
                                                            }
                                                },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = YellowLogo,
                                            contentColor = DarkBackground
                                        )
                                    ) {
                                        Text(
                                            text = "Publicar Menú",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                "PUBLICADO" -> {

                                    Text(
                                        text = "Los clientes ya pueden consultar este menú.",
                                        color = TextMuted,
                                        fontSize = 12.sp
                                    )

                                    Button(
                                        onClick = {
                                            confirmarCierre = true
                                        },
                                        enabled = !cargando,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ErrorRed,
                                            contentColor = TextWhite
                                        )
                                    ) {
                                        Text("Cerrar Menú")
                                    }
                                }

                                "CERRADO" -> {
                                    Text(
                                        text = "Esta jornada ya no admite pedidos.",
                                        color = TextMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECCIÓN 2: DETALLES DEL MENÚ DIARIO
            if (menu != null) {

                item {
                    Text(
                        text = "Platos del Menú (${detalles.size})",
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (detalles.isEmpty()) {
                    item {
                        Text(
                            text = "Todavía no has incorporado platos.",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }

                items(
                    items = detalles,
                    key = { "detalle_${it.idMenuDetalle}" }
                ) { detalle ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = DarkSurface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = detalle.nombrePlato,
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = detalle.codigoCategoria,
                                color = TextMuted,
                                fontSize = 11.sp
                            )

                            Text(
                                text = "Precio del menú: $${detalle.precioMenu}",
                                color = YellowLogo,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (detalle.disponible) {
                                        "Disponible"
                                    } else {
                                        "Agotado / No disponible"
                                    },
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )

                                Switch(
                                    checked = detalle.disponible,
                                    enabled = !cargando &&
                                            menu.estado != "CERRADO",
                                    onCheckedChange = {
                                        viewModel.cambiarDisponibilidadDetalle(
                                            detalle
                                        )
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedTrackColor = YellowLogo
                                    )
                                )
                            }

                            if (menu.estado == "BORRADOR") {

                                Row(
                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {

                                    TextButton(
                                        onClick = {
                                            viewModel.limpiarError()
                                            detalleEditar = detalle
                                        },
                                        enabled = !cargando
                                    ) {
                                        Text(
                                            text = "Editar precio",
                                            color = YellowLogo
                                        )
                                    }

                                    TextButton(
                                        onClick = {
                                            viewModel.eliminarDetalle(
                                                detalle.idMenuDetalle
                                            )
                                        },
                                        enabled = !cargando
                                    ) {
                                        Text(
                                            text = "Retirar",
                                            color = ErrorRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECCIÓN 3: REGISTRO DE PLATOS
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = DarkSurface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            text = "Agregar Opciones Para La Comanda",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        FormularioPlatoAdmin(
                            plato = null,
                            cargando = cargando,
                            errorServidor = error,
                            onGuardar = {
                                    nombre, descripcion, precio, categoria, onExito ->

                                viewModel.agregarPlato(
                                    nombre = nombre,
                                    descripcion = descripcion,
                                    precio = precio,
                                    categoria = categoria,
                                    onExito = onExito
                                )
                            }
                        )
                    }
                }
            }

            // SECCIÓN 4: CATÁLOGO DE PLATOS
            item {
                Text(
                    text = "Catálogo de Opciones (${listaPlatos.size})",
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            items(
                items = listaPlatos,
                key = { "plato_${it.id}" }
            ) { plato ->

                val incorporado = detalles.any {
                    it.idPlato == plato.id
                }

                ItemComponenteAdmin(
                    plato = plato,
                    cargando = cargando,
                    incorporado = incorporado,
                    puedeAgregar = menu?.estado == "BORRADOR" &&
                            plato.disponible &&
                            !incorporado,

                    onToggle = {
                        viewModel.toggleDisponibilidad(plato.id)
                    },

                    onEditar = {
                        viewModel.limpiarError()
                        platoEditar = plato
                    },

                    onEliminar = {
                        platoEliminar = plato
                    },

                    onAgregarMenu = {
                        viewModel.limpiarError()
                        platoAgregar = plato
                    }
                )
            }
        }
    }

    // DIÁLOGO PARA EDITAR UN PLATO DEL CATÁLOGO
    platoEditar?.let { plato ->

        AlertDialog(
            onDismissRequest = {
                if (!cargando) platoEditar = null
            },
            containerColor = DarkSurface,
            title = {
                Text(
                    text = "Editar Plato",
                    color = YellowLogo,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    FormularioPlatoAdmin(
                        plato = plato,
                        cargando = cargando,
                        errorServidor = error,
                        onGuardar = {
                                nombre, descripcion, precio, categoria, _ ->

                            viewModel.editarPlato(
                                plato = plato.copy(
                                    nombre = nombre.trim(),
                                    descripcion = descripcion.trim(),
                                    precio = precio,
                                    categoria = categoria
                                ),
                                onExito = {
                                    platoEditar = null
                                }
                            )
                        }
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { platoEditar = null },
                    enabled = !cargando
                ) {
                    Text("Cancelar", color = TextMuted)
                }
            }
        )
    }

    // DIÁLOGO PARA INCORPORAR UN PLATO AL MENÚ
    platoAgregar?.let { plato ->

        DialogoPrecioMenu(
            titulo = "Agregar al Menú",
            nombrePlato = plato.nombre,
            precioInicial = plato.precio,
            cargando = cargando,
            errorServidor = error,

            onCancelar = {
                platoAgregar = null
            },

            onConfirmar = { precio ->
                viewModel.agregarPlatoAlMenu(
                    plato = plato,
                    precio = precio,
                    onExito = {
                        platoAgregar = null
                    }
                )
            }
        )
    }

    // DIÁLOGO PARA ACTUALIZAR EL PRECIO DEL MENÚ
    detalleEditar?.let { detalle ->

        DialogoPrecioMenu(
            titulo = "Editar Precio del Menú",
            nombrePlato = detalle.nombrePlato,
            precioInicial = detalle.precioMenu,
            cargando = cargando,
            errorServidor = error,

            onCancelar = {
                detalleEditar = null
            },

            onConfirmar = { precio ->
                viewModel.editarPrecioMenu(
                    detalle = detalle,
                    precio = precio,
                    onExito = {
                        detalleEditar = null
                    }
                )
            }
        )
    }

    // CONFIRMACIÓN DE DESACTIVACIÓN
    platoEliminar?.let { plato ->

        AlertDialog(
            onDismissRequest = { platoEliminar = null },
            containerColor = DarkSurface,
            title = {
                Text("Desactivar Plato", color = YellowLogo)
            },
            text = {
                Text(
                    text = "¿Deseas desactivar ${plato.nombre}?",
                    color = TextWhite
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminarPlato(plato.id)
                        platoEliminar = null
                    },
                    enabled = !cargando
                ) {
                    Text("Desactivar", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { platoEliminar = null }) {
                    Text("Cancelar", color = TextMuted)
                }
            }
        )
    }

    // CONFIRMACIÓN DEL CIERRE DEL MENÚ
    if (confirmarCierre) {

        AlertDialog(
            onDismissRequest = { confirmarCierre = false },
            containerColor = DarkSurface,
            title = {
                Text("Cerrar Menú", color = YellowLogo)
            },
            text = {
                Text(
                    text = "Los clientes ya no podrán realizar nuevos pedidos para esta jornada.",
                    color = TextWhite
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cerrarMenu()
                        confirmarCierre = false
                    },
                    enabled = !cargando
                ) {
                    Text("Cerrar Menú", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmarCierre = false }
                ) {
                    Text("Cancelar", color = TextMuted)
                }
            }
        )
    }
}

// FORMULARIO REUTILIZABLE PARA CREAR Y EDITAR PLATOS
@Composable
private fun FormularioPlatoAdmin(
    plato: Plato?,
    cargando: Boolean,
    errorServidor: String?,
    onGuardar: (
        String,
        String,
        Int,
        String,
        () -> Unit
    ) -> Unit
) {

    val categorias = listOf(
        "PROTEINA",
        "FONDO",
        "ACOMPAÑAMIENTO",
        "ENSALADA",
        "POSTRE",
        "BEBIDA"
    )

    var nombre by remember(plato?.id) {
        mutableStateOf(plato?.nombre.orEmpty())
    }

    var descripcion by remember(plato?.id) {
        mutableStateOf(plato?.descripcion.orEmpty())
    }

    var precio by remember(plato?.id) {
        mutableStateOf(plato?.precio?.toString().orEmpty())
    }

    var categoria by remember(plato?.id) {
        mutableStateOf(plato?.categoria ?: categorias.first())
    }

    var errorLocal by remember {
        mutableStateOf<String?>(null)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            items(categorias) { opcion ->

                FilterChip(
                    selected = categoria == opcion,
                    enabled = !cargando,
                    onClick = {
                        categoria = opcion
                        errorLocal = null
                    },
                    label = {
                        Text(opcion, fontSize = 11.sp)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = YellowLogo,
                        selectedLabelColor = DarkBackground,
                        containerColor = DarkBackground,
                        labelColor = TextMuted
                    )
                )
            }
        }

        CampoAdmin(
            valor = nombre,
            etiqueta = "Nombre de la Opción",
            habilitado = !cargando,
            onValueChange = {
                nombre = it.take(100)
                errorLocal = null
            }
        )

        CampoAdmin(
            valor = descripcion,
            etiqueta = "Descripción (Opcional)",
            habilitado = !cargando,
            onValueChange = {
                descripcion = it.take(500)
                errorLocal = null
            }
        )

        CampoAdmin(
            valor = precio,
            etiqueta = "Precio Individual ($)",
            habilitado = !cargando,
            numerico = true,
            onValueChange = {
                precio = it
                    .filter { caracter -> caracter in '0'..'9' }
                    .take(10)

                errorLocal = null
            }
        )

        errorLocal?.let {
            Text(
                text = it,
                color = ErrorRed,
                fontSize = 12.sp
            )
        }

        errorServidor?.let {
            Text(
                text = it,
                color = ErrorRed,
                fontSize = 12.sp
            )
        }

        Button(
            onClick = {

                val precioInt = precio.toIntOrNull()

                when {

                    nombre.isBlank() -> {
                        errorLocal = "Ingresa el nombre del plato"
                    }

                    precioInt == null || precioInt < 0 -> {
                        errorLocal = "Ingresa un precio válido"
                    }

                    else -> {

                        onGuardar(
                            nombre,
                            descripcion,
                            precioInt,
                            categoria
                        ) {

                            // Limpia el formulario solo después del éxito.
                            if (plato == null) {
                                nombre = ""
                                descripcion = ""
                                precio = ""
                                errorLocal = null
                            }
                        }
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = YellowLogo,
                contentColor = DarkBackground
            )
        ) {

            Icon(
                imageVector = if (plato == null) {
                    Icons.Default.Add
                } else {
                    Icons.Default.Edit
                },
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = if (plato == null) {
                    "Guardar Opción"
                } else {
                    "Guardar Cambios"
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// TARJETA DE CADA PLATO DEL CATÁLOGO
@Composable
private fun ItemComponenteAdmin(
    plato: Plato,
    cargando: Boolean,
    incorporado: Boolean,
    puedeAgregar: Boolean,
    onToggle: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    onAgregarMenu: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (plato.disponible) {
                DarkSurface
            } else {
                DarkSurface.copy(alpha = 0.5f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Surface(
                        color = YellowLogo.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = plato.categoria,
                            color = YellowLogo,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(
                                horizontal = 6.dp,
                                vertical = 2.dp
                            )
                        )
                    }

                    Text(
                        text = plato.nombre,
                        color = if (plato.disponible) {
                            TextWhite
                        } else {
                            TextMuted
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    if (plato.descripcion.isNotBlank()) {
                        Text(
                            text = plato.descripcion,
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }

                    Text(
                        text = "Precio catálogo: $${plato.precio}",
                        color = YellowLogo,
                        fontSize = 12.sp
                    )
                }

                Switch(
                    checked = plato.disponible,
                    enabled = !cargando,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = YellowLogo,
                        uncheckedTrackColor = DarkBackground
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onEditar,
                    enabled = !cargando
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar plato",
                        tint = YellowLogo
                    )
                }

                IconButton(
                    onClick = onEliminar,
                    enabled = !cargando && plato.disponible
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Desactivar plato",
                        tint = ErrorRed
                    )
                }
            }

            if (incorporado) {

                Text(
                    text = "Incluido en el menú seleccionado",
                    color = Color(0xFF81C784),
                    fontSize = 12.sp
                )

            } else if (puedeAgregar) {

                Button(
                    onClick = onAgregarMenu,
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = YellowLogo,
                        contentColor = DarkBackground
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text("Agregar al Menú")
                }
            }
        }
    }
}

// DIÁLOGO PARA ESTABLECER EL PRECIO DE LA JORNADA
@Composable
private fun DialogoPrecioMenu(
    titulo: String,
    nombrePlato: String,
    precioInicial: Int,
    cargando: Boolean,
    errorServidor: String?,
    onCancelar: () -> Unit,
    onConfirmar: (Int) -> Unit
) {

    var precio by remember(nombrePlato, precioInicial) {
        mutableStateOf(precioInicial.toString())
    }

    val precioValido = precio.toIntOrNull()

    AlertDialog(
        onDismissRequest = {
            if (!cargando) onCancelar()
        },
        containerColor = DarkSurface,
        title = {
            Text(
                text = titulo,
                color = YellowLogo,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = nombrePlato,
                    color = TextWhite
                )

                CampoAdmin(
                    valor = precio,
                    etiqueta = "Precio del Menú ($)",
                    habilitado = !cargando,
                    numerico = true,
                    onValueChange = {
                        precio = it
                            .filter { caracter -> caracter in '0'..'9' }
                            .take(10)
                    }
                )

                errorServidor?.let {
                    Text(
                        text = it,
                        color = ErrorRed,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    precioValido?.let { onConfirmar(it) }
                },
                enabled = !cargando &&
                        precioValido != null &&
                        precioValido >= 0
            ) {
                Text("Guardar", color = YellowLogo)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onCancelar,
                enabled = !cargando
            ) {
                Text("Cancelar", color = TextMuted)
            }
        }
    )
}

// CAMPO DE TEXTO REUTILIZABLE DEL ADMINISTRADOR
@Composable
private fun CampoAdmin(
    valor: String,
    etiqueta: String,
    habilitado: Boolean,
    numerico: Boolean = false,
    onValueChange: (String) -> Unit
) {

    OutlinedTextField(
        value = valor,
        onValueChange = onValueChange,
        enabled = habilitado,
        label = { Text(etiqueta) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numerico) {
                KeyboardType.Number
            } else {
                KeyboardType.Text
            }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = YellowLogo,
            unfocusedBorderColor = TextMuted,
            focusedLabelColor = YellowLogo,
            unfocusedLabelColor = TextMuted,
            focusedTextColor = TextWhite,
            unfocusedTextColor = TextWhite
        )
    )
}