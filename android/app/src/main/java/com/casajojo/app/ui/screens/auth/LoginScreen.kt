package com.casajojo.app.ui.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.casajojo.app.R
import com.casajojo.app.model.ClienteUiState
import com.casajojo.app.ui.theme.DarkBackground
import com.casajojo.app.ui.theme.DarkSurface
import com.casajojo.app.ui.theme.ErrorRed
import com.casajojo.app.ui.theme.TextMuted
import com.casajojo.app.ui.theme.TextWhite
import com.casajojo.app.ui.theme.YellowLogo
import com.casajojo.app.viewmodel.ClienteViewModel

enum class PerfilAcceso {
    CLIENTE, CAJA, ADMIN
}

@Composable
fun LoginScreen(
    clienteViewModel: ClienteViewModel = viewModel(),
    onNavigateToCliente: (
        nombre: String,
        telefono: String,
        idCliente: Int
    ) -> Unit,
    onNavigateToCaja: () -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    var showMenuLateral by remember { mutableStateOf(false) }
    var perfilSeleccionado by remember {
        mutableStateOf(PerfilAcceso.CLIENTE)
    }

    val estadoCliente by clienteViewModel.estado.collectAsState()
    val cargando by clienteViewModel.cargando.collectAsState()
    val error by clienteViewModel.error.collectAsState()

    // CONTENEDOR PRINCIPAL
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // BARRA SUPERIOR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = { showMenuLateral = true },
                    enabled = !cargando,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(DarkSurface)
                        .border(
                            1.dp,
                            TextMuted.copy(alpha = 0.25f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Abrir menú de perfiles",
                        tint = TextWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // LOGO
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
                    .border(
                        2.dp,
                        YellowLogo.copy(alpha = 0.25f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo La Casa De JoJo",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Bienvenido a\nLa Casa Jo-Jo",
                style = MaterialTheme.typography.headlineMedium.copy(
                    lineHeight = 32.sp
                ),
                color = YellowLogo,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // CONTENIDO SEGÚN EL PERFIL SELECCIONADO
            AnimatedContent(
                targetState = perfilSeleccionado,
                label = "TransicionPerfilAcceso"
            ) { perfilActual ->

                when (perfilActual) {

                    PerfilAcceso.CLIENTE -> {
                        TarjetaIngresoCliente(
                            estadoCliente = estadoCliente,
                            onNombreChange = {
                                clienteViewModel.onNombreChange(it)
                                clienteViewModel.limpiarError()
                            },
                            onTelefonoChange = {
                                clienteViewModel.onTelefonoChange(it)
                                clienteViewModel.limpiarError()
                            },
                            cargando = cargando,
                            error = error,
                            onIngresarClick = {

                                // Identifica al cliente mediante el backend.
                                clienteViewModel.ingresarCliente { cliente ->

                                    // Navega únicamente si la solicitud fue exitosa.
                                    onNavigateToCliente(
                                        cliente.nombre,
                                        cliente.telefono,
                                        cliente.idCliente
                                    )
                                }
                            }
                        )
                    }

                    PerfilAcceso.CAJA -> {
                        TarjetaIngresoSecundario(
                            titulo = "Acceso Operador de Caja",
                            subtitulo = "Acceso directo a la recepción y gestión de comandas.",
                            textoBoton = "Ingresar a Caja",
                            onIngresarClick = onNavigateToCaja,
                            onVolverClienteClick = {
                                perfilSeleccionado = PerfilAcceso.CLIENTE
                            }
                        )
                    }

                    PerfilAcceso.ADMIN -> {
                        TarjetaIngresoSecundario(
                            titulo = "Acceso Administrador",
                            subtitulo = "Acceso directo a la administración de minuta y precios.",
                            textoBoton = "Ingresar a Admin",
                            onIngresarClick = onNavigateToAdmin,
                            onVolverClienteClick = {
                                perfilSeleccionado = PerfilAcceso.CLIENTE
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // FONDO OSCURECIDO DEL MENÚ LATERAL
        AnimatedVisibility(
            visible = showMenuLateral,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .clickable(
                        interactionSource = remember {
                            MutableInteractionSource()
                        },
                        indication = null
                    ) {
                        showMenuLateral = false
                    }
            )
        }

        // MENÚ LATERAL DERECHO
        AnimatedVisibility(
            visible = showMenuLateral,
            enter = slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth }
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth }
            ),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.75f),
                color = Color(0xFF181818),
                shape = RoundedCornerShape(
                    topStart = 28.dp,
                    bottomStart = 28.dp
                ),
                tonalElevation = 12.dp,
                border = BorderStroke(
                    1.dp,
                    TextMuted.copy(alpha = 0.15f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(
                            horizontal = 20.dp,
                            vertical = 20.dp
                        ),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {

                        // ENCABEZADO DEL MENÚ
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "LA CASA JO-JO",
                                    color = YellowLogo,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "Seleccionar Perfil",
                                    color = TextWhite,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(
                                onClick = { showMenuLateral = false },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DarkSurface)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar menú",
                                    tint = TextWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Elige el perfil para acceder a las funciones del sistema.",
                            color = TextMuted,
                            fontSize = 13.sp,
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // PERFIL CLIENTE
                        TarjetaOpcionPerfilDrawer(
                            titulo = "Cliente",
                            subtitulo = "Armar comanda y hora de retiro",
                            icono = Icons.Default.Person,
                            seleccionado =
                                perfilSeleccionado == PerfilAcceso.CLIENTE,
                            onClick = {
                                if (!cargando) {
                                    perfilSeleccionado = PerfilAcceso.CLIENTE
                                    showMenuLateral = false
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // PERFIL CAJA
                        TarjetaOpcionPerfilDrawer(
                            titulo = "Operador de Caja",
                            subtitulo = "Recepción y cambio de estados",
                            icono = Icons.Default.ShoppingCart,
                            seleccionado =
                                perfilSeleccionado == PerfilAcceso.CAJA,
                            onClick = {
                                if (!cargando) {
                                    perfilSeleccionado = PerfilAcceso.CAJA
                                    showMenuLateral = false
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // PERFIL ADMINISTRADOR
                        TarjetaOpcionPerfilDrawer(
                            titulo = "Administrador",
                            subtitulo = "Gestión de menú y precios",
                            icono = Icons.Default.Lock,
                            seleccionado =
                                perfilSeleccionado == PerfilAcceso.ADMIN,
                            onClick = {
                                if (!cargando) {
                                    perfilSeleccionado = PerfilAcceso.ADMIN
                                    showMenuLateral = false
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// TARJETA DE IDENTIFICACIÓN DEL CLIENTE
@Composable
private fun TarjetaIngresoCliente(
    estadoCliente: ClienteUiState,
    onNombreChange: (String) -> Unit,
    onTelefonoChange: (String) -> Unit,
    cargando: Boolean,
    error: String?,
    onIngresarClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface
        ),
        border = BorderStroke(
            1.dp,
            TextMuted.copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Ingresa tus datos para la comanda",
                color = TextMuted,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // CAMPO NOMBRE COMPLETO
            Text(
                text = "Nombre Completo",
                color = TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = estadoCliente.nombre,
                onValueChange = onNombreChange,
                enabled = !cargando,
                placeholder = {
                    Text(
                        "Juan Pérez",
                        color = TextMuted,
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = if (estadoCliente.errores.nombre != null) {
                            ErrorRed
                        } else {
                            TextMuted
                        },
                        modifier = Modifier.size(18.dp)
                    )
                },
                isError = estadoCliente.errores.nombre != null,
                supportingText = {
                    estadoCliente.errores.nombre?.let { mensaje ->
                        Text(
                            text = mensaje,
                            color = ErrorRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(
                    color = TextWhite,
                    fontSize = 15.sp
                ),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = YellowLogo,
                    unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                    focusedContainerColor =
                        DarkBackground.copy(alpha = 0.6f),
                    unfocusedContainerColor =
                        DarkBackground.copy(alpha = 0.6f),
                    errorBorderColor = ErrorRed
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // CAMPO NÚMERO CELULAR
            Text(
                text = "Número Celular",
                color = TextWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = estadoCliente.telefono,
                enabled = !cargando,
                onValueChange = { entrada ->
                    if (
                        entrada.all { it in '0'..'9' } &&
                        entrada.length <= 8
                    ) {
                        onTelefonoChange(entrada)
                    }
                },
                placeholder = {
                    Text(
                        "12345678",
                        color = TextMuted,
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = if (estadoCliente.errores.telefono != null) {
                            ErrorRed
                        } else {
                            TextMuted
                        },
                        modifier = Modifier.size(18.dp)
                    )
                },
                prefix = {
                    Text(
                        text = "+569 ",
                        color = YellowLogo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                },
                isError = estadoCliente.errores.telefono != null,
                supportingText = {
                    estadoCliente.errores.telefono?.let { mensaje ->
                        Text(
                            text = mensaje,
                            color = ErrorRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone
                ),
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(
                    color = TextWhite,
                    fontSize = 15.sp
                ),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = YellowLogo,
                    unfocusedBorderColor = TextMuted.copy(alpha = 0.3f),
                    focusedContainerColor =
                        DarkBackground.copy(alpha = 0.6f),
                    unfocusedContainerColor =
                        DarkBackground.copy(alpha = 0.6f),
                    errorBorderColor = ErrorRed
                )
            )

            // ERRORES DEL BACKEND
            error?.let { mensaje ->
                Text(
                    text = mensaje,
                    color = ErrorRed,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // BOTÓN DE INGRESO
            Button(
                onClick = onIngresarClick,
                enabled = !cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = YellowLogo
                )
            ) {
                if (cargando) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = TextWhite,
                        strokeWidth = 2.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Ingresando...",
                        color = TextWhite
                    )

                } else {

                    Text(
                        text = "Ingresar",
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = TextWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// TARJETA DE ACCESO PARA CAJA Y ADMINISTRADOR
@Composable
private fun TarjetaIngresoSecundario(
    titulo: String,
    subtitulo: String,
    textoBoton: String,
    onIngresarClick: () -> Unit,
    onVolverClienteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface
        ),
        border = BorderStroke(
            1.dp,
            TextMuted.copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = titulo,
                color = YellowLogo,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = subtitulo,
                color = TextMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onIngresarClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = YellowLogo
                )
            ) {
                Text(
                    text = textoBoton,
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(10.dp))

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = TextWhite,
                    modifier = Modifier.size(18.dp)
                )
            }

            TextButton(
                onClick = onVolverClienteClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "Volver a Ingreso Cliente",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// TARJETA DE OPCIÓN DEL MENÚ LATERAL
@Composable
private fun TarjetaOpcionPerfilDrawer(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionado) {
                YellowLogo.copy(alpha = 0.14f)
            } else {
                DarkBackground.copy(alpha = 0.55f)
            }
        ),
        border = BorderStroke(
            width = if (seleccionado) 1.5.dp else 1.dp,
            color = if (seleccionado) {
                YellowLogo
            } else {
                YellowLogo.copy(alpha = 0.25f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = YellowLogo,
                    modifier = Modifier.size(22.dp)
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = YellowLogo,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = titulo,
                color = TextWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitulo,
                color = TextMuted,
                fontSize = 12.sp
            )
        }
    }
}